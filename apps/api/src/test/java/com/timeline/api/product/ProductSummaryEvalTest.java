package com.timeline.api.product;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.timeline.api.ai.AiClient;
import com.timeline.api.ai.AiConfig;
import com.timeline.api.ai.AiProperties;
import com.timeline.api.ai.AiProvider;
import com.timeline.api.version.Version;
import com.timeline.api.version.VersionRepository;
import dev.langchain4j.model.chat.ChatModel;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

/**
 * Live LLM evaluation tests for {@link ProductSummaryService}.
 * Excluded from default {@code pnpm test}; run explicitly via {@code pnpm eval} with a live LLM endpoint.
 */
@Tag("eval")
class ProductSummaryEvalTest {

    private ProductRepository productRepository;
    private VersionRepository versionRepository;
    private ProductSummaryService service;

    @BeforeEach
    void setUp() {
        AiProperties properties = loadPropertiesFromEnv();
        ChatModel chatModel = new AiConfig().chatModel(properties);
        AiClient aiClient = new AiClient(chatModel);

        productRepository = mock(ProductRepository.class);
        versionRepository = mock(VersionRepository.class);
        service = new ProductSummaryService(
                productRepository,
                versionRepository,
                aiClient,
                properties,
                JsonMapper.builder().build());
    }

    @Test
    void evalLatestVersionReturnsStructuredAndGroundedInsights() {
        Product product = product("p1", "Windows 11");
        Version latest = version(
                "24H2",
                "Hudson Valley",
                LocalDate.of(2024, 10, 1),
                "Annual feature update with Copilot+ PC enhancements and Wi-Fi 7 support.");

        when(productRepository.findById("p1")).thenReturn(Optional.of(product));
        when(versionRepository.findTopByProductIdOrderByLaunchDateDesc("p1")).thenReturn(Optional.of(latest));

        SummarizeResponse response = service.summarize("p1", null);
        TimelineInsights insights = response.insights();

        assertNoThinkingTags(insights);
        assertThat(insights.overview()).isNotBlank();
        assertThat(insights.highlights()).isNotEmpty();
        assertThat(insights.evolution()).isNotBlank();
        assertNotableVersionsGrounded(insights, List.of(latest));
    }

    @Test
    void evalRangeSummaryCoversMultipleVersionsWithoutHallucinatingVersions() {
        Product product = product("p1", "Windows 11");
        List<Version> range = List.of(
                version(
                        "21H2",
                        "Sun Valley",
                        LocalDate.of(2021, 10, 5),
                        "Initial Windows 11 release with centered Start menu."),
                version(
                        "22H2",
                        null,
                        LocalDate.of(2022, 9, 20),
                        "Added Start menu folders, taskbar overflow, and accessibility updates."),
                version(
                        "24H2",
                        "Hudson Valley",
                        LocalDate.of(2024, 10, 1),
                        "Annual feature update with Copilot+ PC enhancements and Wi-Fi 7 support."));

        LocalDate from = LocalDate.of(2021, 10, 1);
        LocalDate to = LocalDate.of(2024, 12, 31);

        when(productRepository.findById("p1")).thenReturn(Optional.of(product));
        when(versionRepository.findByProductIdAndLaunchDateRange("p1", from, to))
                .thenReturn(range);

        SummarizeResponse response = service.summarize("p1", new SummarizeRequest(from, to, null));
        TimelineInsights insights = response.insights();

        assertNoThinkingTags(insights);
        assertThat(insights.overview()).isNotBlank();
        assertThat(insights.highlights()).isNotEmpty();
        assertThat(insights.evolution()).isNotBlank();
        assertNotableVersionsGrounded(insights, range);
    }

    @Test
    void evalFocusParameterSteersInsightsTowardRequestedTopic() {
        Product product = product("p1", "Acme Browser");
        List<Version> range = List.of(
                version("1.0", null, LocalDate.of(2023, 1, 10), "Initial release with tab groups and custom themes."),
                version(
                        "1.1",
                        null,
                        LocalDate.of(2023, 6, 15),
                        "Added passkey authentication, sandboxed extensions, and TLS 1.3 enforcement."),
                version("1.2", null, LocalDate.of(2024, 2, 1), "Redesigned bookmarks bar and reading mode."));

        LocalDate from = LocalDate.of(2023, 1, 1);
        LocalDate to = LocalDate.of(2024, 12, 31);

        when(productRepository.findById("p1")).thenReturn(Optional.of(product));
        when(versionRepository.findByProductIdAndLaunchDateRange("p1", from, to))
                .thenReturn(range);

        SummarizeResponse response = service.summarize("p1", new SummarizeRequest(from, to, "security"));
        TimelineInsights insights = response.insights();

        assertNoThinkingTags(insights);
        assertThat(insights.highlights()).isNotEmpty();
        assertNotableVersionsGrounded(insights, range);

        String combinedText = (insights.overview() + " " + String.join(" ", insights.highlights()) + " "
                        + insights.evolution())
                .toLowerCase();
        assertThat(combinedText).containsAnyOf("passkey", "sandbox", "tls", "security", "1.1");
    }

    private static void assertNoThinkingTags(TimelineInsights insights) {
        assertThat(insights.overview()).doesNotContain("<think>").doesNotContain("</think>");
        assertThat(insights.evolution()).doesNotContain("<think>").doesNotContain("</think>");
        insights.highlights()
                .forEach(h -> assertThat(h).doesNotContain("<think>").doesNotContain("</think>"));
    }

    private static void assertNotableVersionsGrounded(TimelineInsights insights, List<Version> inputVersions) {
        Set<String> validNumbers =
                inputVersions.stream().map(Version::getNumber).collect(Collectors.toSet());
        Set<String> validDates =
                inputVersions.stream().map(v -> v.getLaunchDate().toString()).collect(Collectors.toSet());

        for (NotableVersion nv : insights.notableVersions()) {
            assertThat(validNumbers).contains(nv.number());
            assertThat(validDates).contains(nv.launchDate());
            assertThat(nv.reason()).isNotBlank();
        }
    }

    private static AiProperties loadPropertiesFromEnv() {
        AiProperties props = new AiProperties();
        String provider = System.getenv("AI_PROVIDER");
        if (provider != null && !provider.isBlank()) {
            props.setProvider(AiProvider.valueOf(provider.trim().toUpperCase()));
        }
        String baseUrl = System.getenv("AI_BASE_URL");
        if (baseUrl != null && !baseUrl.isBlank()) {
            props.setBaseUrl(baseUrl);
        }
        String apiKey = System.getenv("AI_API_KEY");
        if (apiKey != null && !apiKey.isBlank()) {
            props.setApiKey(apiKey);
        }
        String modelName = System.getenv("AI_MODEL_NAME");
        if (modelName != null && !modelName.isBlank()) {
            props.setModelName(modelName);
        }
        return props;
    }

    private static Product product(String id, String name) {
        Product p = new Product();
        p.setId(id);
        p.setName(name);
        p.setVendorId("v1");
        return p;
    }

    private static Version version(String number, String codeName, LocalDate launchDate, String description) {
        Version v = new Version();
        v.setNumber(number);
        v.setCodeName(codeName);
        v.setLaunchDate(launchDate);
        v.setDescription(description);
        v.setProductId("p1");
        return v;
    }
}
