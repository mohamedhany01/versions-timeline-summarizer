package com.timeline.api.product;

import com.timeline.api.ai.AiClient;
import com.timeline.api.ai.AiProperties;
import com.timeline.api.version.Version;
import com.timeline.api.version.VersionRepository;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;

/** Summarizes a product's version timeline (latest version or date range) using the configured LLM. */
@Service
@RequiredArgsConstructor
public class ProductSummaryService {

    private static final int MAX_DESCRIPTION_CHARS = 800;

    static final String SYSTEM_PROMPT = """
            You are a release-timeline analyst. Summarize the provided product versions into structured insights.
            Base your response strictly on the provided version entries—do not invent features, dates, or versions.
            Reference specific version numbers and launch dates when relevant.
            Respond ONLY with valid JSON (no markdown fences, no extra text) matching this exact schema:
            {
              "overview": "1-3 sentence summary of the release(s)",
              "highlights": ["key theme or change 1", "key theme or change 2"],
              "evolution": "1-2 sentences describing how the product evolved across these releases (or key takeaway for a single release)",
              "notableVersions": [
                {"number": "exact version number only (without codeName)", "launchDate": "YYYY-MM-DD", "reason": "why it stands out"}
              ]
            }
            """;

    private final ProductRepository productRepository;
    private final VersionRepository versionRepository;
    private final AiClient aiClient;
    private final AiProperties aiProperties;
    private final ObjectMapper objectMapper;

    /** Summarizes either the latest version (when no range is given) or versions within the requested launchDate range. */
    public SummarizeResponse summarize(String productId, SummarizeRequest request) {
        Product product = productRepository
                .findById(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));

        LocalDate from = request != null ? request.from() : null;
        LocalDate to = request != null ? request.to() : null;
        String focus = request != null ? request.focus() : null;

        if (from != null && to != null && from.isAfter(to)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "'from' date must not be after 'to' date");
        }

        List<Version> versions = fetchVersions(productId, from, to);
        if (versions.isEmpty()) {
            TimelineInsights emptyInsights =
                    new TimelineInsights("No versions found for the selected criteria.", List.of(), "", List.of());
            return new SummarizeResponse(product.getId(), product.getName(), from, to, 0, emptyInsights);
        }

        int maxVersions = aiProperties.getMaxVersions();
        if (versions.size() > maxVersions) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Selected range contains "
                            + versions.size()
                            + " versions, which exceeds the maximum of "
                            + maxVersions
                            + ". Please narrow the date range.");
        }

        LocalDate effectiveFrom = from != null ? from : versions.getFirst().getLaunchDate();
        LocalDate effectiveTo = to != null ? to : versions.getLast().getLaunchDate();

        String userPrompt = buildUserPrompt(product, versions, effectiveFrom, effectiveTo, focus);
        String rawReply = aiClient.chat(SYSTEM_PROMPT, userPrompt);
        TimelineInsights insights = parseInsights(rawReply);

        return new SummarizeResponse(
                product.getId(), product.getName(), effectiveFrom, effectiveTo, versions.size(), insights);
    }

    private List<Version> fetchVersions(String productId, LocalDate from, LocalDate to) {
        if (from == null && to == null) {
            return versionRepository
                    .findTopByProductIdOrderByLaunchDateDesc(productId)
                    .map(List::of)
                    .orElseGet(List::of);
        }
        if (from != null && to != null) {
            return versionRepository.findByProductIdAndLaunchDateRange(productId, from, to);
        }
        if (from != null) {
            return versionRepository.findByProductIdAndLaunchDateGreaterThanEqualOrderByLaunchDateAsc(productId, from);
        }
        return versionRepository.findByProductIdAndLaunchDateLessThanEqualOrderByLaunchDateAsc(productId, to);
    }

    private String buildUserPrompt(
            Product product, List<Version> versions, LocalDate from, LocalDate to, String focus) {
        StringBuilder sb = new StringBuilder();
        sb.append("Product: ").append(product.getName()).append('\n');
        sb.append("Range: ").append(from).append(" to ").append(to).append('\n');
        sb.append("Versions (").append(versions.size()).append("):\n");
        for (Version version : versions) {
            sb.append("- version: ").append(version.getNumber());
            if (version.getCodeName() != null && !version.getCodeName().isBlank()) {
                sb.append(" | codeName: ").append(version.getCodeName());
            }
            sb.append(" | launchDate: ")
                    .append(version.getLaunchDate())
                    .append(" | notes: ")
                    .append(truncate(version.getDescription()))
                    .append('\n');
        }
        if (focus != null && !focus.isBlank()) {
            sb.append("\nFocus area requested by user: ").append(focus.trim()).append('\n');
        }
        return sb.toString();
    }

    private static String truncate(String text) {
        if (text == null) {
            return "";
        }
        String normalized = text.replaceAll("\\s+", " ").trim();
        if (normalized.length() <= MAX_DESCRIPTION_CHARS) {
            return normalized;
        }
        return normalized.substring(0, MAX_DESCRIPTION_CHARS) + "...";
    }

    TimelineInsights parseInsights(String rawReply) {
        String cleaned = stripCodeFences(rawReply);
        if (cleaned.isEmpty()) {
            return new TimelineInsights("", List.of(), "", List.of());
        }
        try {
            TimelineInsights parsed = objectMapper.readValue(cleaned, TimelineInsights.class);
            return new TimelineInsights(
                    parsed.overview() != null ? parsed.overview() : "",
                    parsed.highlights() != null ? parsed.highlights() : List.of(),
                    parsed.evolution() != null ? parsed.evolution() : "",
                    parsed.notableVersions() != null ? parsed.notableVersions() : List.of());
        } catch (Exception ex) {
            return new TimelineInsights(cleaned, List.of(), "", List.of());
        }
    }

    private static String stripCodeFences(String text) {
        if (text == null) {
            return "";
        }
        String trimmed = text.trim();
        if (trimmed.startsWith("```")) {
            int firstNewline = trimmed.indexOf('\n');
            if (firstNewline != -1) {
                trimmed = trimmed.substring(firstNewline + 1);
            }
            if (trimmed.endsWith("```")) {
                trimmed = trimmed.substring(0, trimmed.length() - 3);
            }
        }
        return trimmed.trim();
    }
}
