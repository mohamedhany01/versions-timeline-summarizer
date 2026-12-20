package com.timeline.api.product;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.timeline.api.version.VersionRepository;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductRepository productRepository;

    @MockitoBean
    private VersionRepository versionRepository;

    @MockitoBean
    private ProductSummaryService productSummaryService;

    @Test
    void listProductsByVendorIdFiltersResults() throws Exception {
        Product p = new Product();
        p.setId("p1");
        p.setName("Windows 11");
        p.setVendorId("v1");
        when(productRepository.findByVendorId("v1")).thenReturn(List.of(p));

        mockMvc.perform(get("/api/products").param("vendorId", "v1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Windows 11"));
    }

    @Test
    void summarizeWithoutBodyDelegatesWithNullRequest() throws Exception {
        SummarizeResponse response = new SummarizeResponse(
                "p1",
                "Windows 11",
                LocalDate.of(2024, 10, 1),
                LocalDate.of(2024, 10, 1),
                1,
                new TimelineInsights(
                        "Latest release summary.",
                        List.of("AI features"),
                        "Focused on Copilot+.",
                        List.of(new NotableVersion("24H2", "2024-10-01", "Major update"))));
        when(productSummaryService.summarize(eq("p1"), isNull())).thenReturn(response);

        mockMvc.perform(post("/api/products/p1/summarize"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productId").value("p1"))
                .andExpect(jsonPath("$.versionCount").value(1))
                .andExpect(jsonPath("$.insights.overview").value("Latest release summary."))
                .andExpect(jsonPath("$.insights.notableVersions[0].number").value("24H2"));
    }

    @Test
    void summarizeWithRangeAndFocusReturnsInsights() throws Exception {
        SummarizeResponse response = new SummarizeResponse(
                "p1",
                "Windows 11",
                LocalDate.of(2022, 1, 1),
                LocalDate.of(2024, 12, 31),
                3,
                new TimelineInsights("Range summary.", List.of("Security"), "Steady hardening.", List.of()));
        when(productSummaryService.summarize(eq("p1"), any(SummarizeRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/products/p1/summarize")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"from\":\"2022-01-01\",\"to\":\"2024-12-31\",\"focus\":\"security\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.from").value("2022-01-01"))
                .andExpect(jsonPath("$.to").value("2024-12-31"))
                .andExpect(jsonPath("$.versionCount").value(3))
                .andExpect(jsonPath("$.insights.highlights[0]").value("Security"));
    }
}
