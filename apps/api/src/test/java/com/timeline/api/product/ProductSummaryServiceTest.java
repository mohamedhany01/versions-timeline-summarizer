package com.timeline.api.product;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.timeline.api.ai.AiClient;
import com.timeline.api.ai.AiProperties;
import com.timeline.api.version.Version;
import com.timeline.api.version.VersionRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.json.JsonMapper;

class ProductSummaryServiceTest {

    private ProductRepository productRepository;
    private VersionRepository versionRepository;
    private AiClient aiClient;
    private AiProperties aiProperties;
    private ProductSummaryService service;

    @BeforeEach
    void setUp() {
        productRepository = mock(ProductRepository.class);
        versionRepository = mock(VersionRepository.class);
        aiClient = mock(AiClient.class);
        aiProperties = new AiProperties();
        aiProperties.setMaxVersions(30);
        service = new ProductSummaryService(
                productRepository,
                versionRepository,
                aiClient,
                aiProperties,
                JsonMapper.builder().build());
    }

    @Test
    void summarizeDefaultsToLatestVersionWhenNoRangeProvided() {
        Product product = product("p1", "Windows 11");
        Version latest = version("24H2", "Hudson Valley", LocalDate.of(2024, 10, 1), "Adds Copilot+ features");

        when(productRepository.findById("p1")).thenReturn(Optional.of(product));
        when(versionRepository.findTopByProductIdOrderByLaunchDateDesc("p1")).thenReturn(Optional.of(latest));
        when(aiClient.chat(eq(ProductSummaryService.SYSTEM_PROMPT), anyString()))
                .thenReturn("""
                {
                  "overview": "24H2 introduces Copilot+ features.",
                  "highlights": ["Copilot+ features"],
                  "evolution": "Focuses on AI integration.",
                  "notableVersions": [{"number": "24H2", "launchDate": "2024-10-01", "reason": "Latest release"}]
                }
                """);

        SummarizeResponse response = service.summarize("p1", null);

        assertThat(response.productId()).isEqualTo("p1");
        assertThat(response.productName()).isEqualTo("Windows 11");
        assertThat(response.from()).isEqualTo(LocalDate.of(2024, 10, 1));
        assertThat(response.to()).isEqualTo(LocalDate.of(2024, 10, 1));
        assertThat(response.versionCount()).isEqualTo(1);
        assertThat(response.insights().overview()).isEqualTo("24H2 introduces Copilot+ features.");
        assertThat(response.insights().highlights()).containsExactly("Copilot+ features");
        assertThat(response.insights().notableVersions()).hasSize(1);
    }

    @Test
    void summarizeRangeStripsMarkdownFencesAndIncludesFocusInPrompt() {
        Product product = product("p1", "Windows 11");
        Version v1 = version("22H2", "Sun Valley 2", LocalDate.of(2022, 9, 20), "Tabs in File Explorer");
        Version v2 = version("23H2", null, LocalDate.of(2023, 10, 31), "Copilot preview and security updates");
        LocalDate from = LocalDate.of(2022, 1, 1);
        LocalDate to = LocalDate.of(2023, 12, 31);

        when(productRepository.findById("p1")).thenReturn(Optional.of(product));
        when(versionRepository.findByProductIdAndLaunchDateRange("p1", from, to))
                .thenReturn(List.of(v1, v2));
        when(aiClient.chat(eq(ProductSummaryService.SYSTEM_PROMPT), anyString()))
                .thenReturn("""
                ```json
                {
                  "overview": "Two annual updates.",
                  "highlights": ["Security updates"],
                  "evolution": "Shifted toward AI.",
                  "notableVersions": []
                }
                ```
                """);

        SummarizeResponse response = service.summarize("p1", new SummarizeRequest(from, to, "security"));

        assertThat(response.versionCount()).isEqualTo(2);
        assertThat(response.insights().overview()).isEqualTo("Two annual updates.");
        assertThat(response.insights().highlights()).containsExactly("Security updates");
        verify(aiClient)
                .chat(
                        eq(ProductSummaryService.SYSTEM_PROMPT),
                        argThat(prompt -> prompt.contains("Focus area requested by user: security")
                                && prompt.contains("version: 22H2 | codeName: Sun Valley 2")
                                && prompt.contains("version: 23H2 | launchDate: 2023-10-31")));
    }

    @Test
    void summarizeDegradesGracefullyWhenLlmReturnsPlainText() {
        Product product = product("p1", "Windows 11");
        Version latest = version("24H2", null, LocalDate.of(2024, 10, 1), "Adds Copilot+ features");

        when(productRepository.findById("p1")).thenReturn(Optional.of(product));
        when(versionRepository.findTopByProductIdOrderByLaunchDateDesc("p1")).thenReturn(Optional.of(latest));
        when(aiClient.chat(eq(ProductSummaryService.SYSTEM_PROMPT), anyString()))
                .thenReturn("Plain text summary without JSON.");

        SummarizeResponse response = service.summarize("p1", new SummarizeRequest(null, null, null));

        assertThat(response.insights().overview()).isEqualTo("Plain text summary without JSON.");
        assertThat(response.insights().highlights()).isEmpty();
        assertThat(response.insights().notableVersions()).isEmpty();
    }

    @Test
    void summarizeReturnsEmptyInsightsWithoutCallingLlmWhenNoVersionsMatch() {
        Product product = product("p1", "Windows 11");
        LocalDate from = LocalDate.of(2030, 1, 1);
        LocalDate to = LocalDate.of(2030, 12, 31);

        when(productRepository.findById("p1")).thenReturn(Optional.of(product));
        when(versionRepository.findByProductIdAndLaunchDateRange("p1", from, to))
                .thenReturn(List.of());

        SummarizeResponse response = service.summarize("p1", new SummarizeRequest(from, to, null));

        assertThat(response.versionCount()).isZero();
        assertThat(response.insights().overview()).contains("No versions found");
        verifyNoInteractions(aiClient);
    }

    @Test
    void summarizeThrowsNotFoundWhenProductMissing() {
        when(productRepository.findById("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.summarize("missing", null))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void summarizeThrowsBadRequestWhenFromIsAfterTo() {
        Product product = product("p1", "Windows 11");
        when(productRepository.findById("p1")).thenReturn(Optional.of(product));

        SummarizeRequest request = new SummarizeRequest(LocalDate.of(2025, 1, 1), LocalDate.of(2024, 1, 1), null);

        assertThatThrownBy(() -> service.summarize("p1", request))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
        verifyNoInteractions(aiClient);
    }

    @Test
    void summarizeThrowsBadRequestWhenVersionCountExceedsMaxVersions() {
        aiProperties.setMaxVersions(2);
        Product product = product("p1", "Windows 11");
        LocalDate from = LocalDate.of(2022, 1, 1);
        LocalDate to = LocalDate.of(2024, 12, 31);

        when(productRepository.findById("p1")).thenReturn(Optional.of(product));
        when(versionRepository.findByProductIdAndLaunchDateRange("p1", from, to))
                .thenReturn(List.of(
                        version("1.0", null, LocalDate.of(2022, 1, 1), "v1"),
                        version("2.0", null, LocalDate.of(2023, 1, 1), "v2"),
                        version("3.0", null, LocalDate.of(2024, 1, 1), "v3")));

        assertThatThrownBy(() -> service.summarize("p1", new SummarizeRequest(from, to, null)))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(ex -> {
                    ResponseStatusException rse = (ResponseStatusException) ex;
                    assertThat(rse.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
                    assertThat(rse.getReason()).contains("exceeds the maximum of 2");
                });
        verifyNoInteractions(aiClient);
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
