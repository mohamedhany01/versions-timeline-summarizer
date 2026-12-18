package com.timeline.api.version;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.timeline.api.product.ProductRepository;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(VersionController.class)
class VersionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private VersionRepository versionRepository;

    @MockitoBean
    private ProductRepository productRepository;

    @Test
    void createVersionReturnsCreatedWhenProductExists() throws Exception {
        Version saved = new Version();
        saved.setId("ver1");
        saved.setNumber("21H2");
        saved.setCodeName("Sun Valley");
        saved.setLaunchDate(LocalDate.of(2021, 10, 5));
        saved.setDescription("Initial Windows 11 release");
        saved.setProductId("p1");

        when(productRepository.existsById("p1")).thenReturn(true);
        when(versionRepository.save(any(Version.class))).thenReturn(saved);

        mockMvc.perform(post("/api/versions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                        {
                                          "number": "21H2",
                                          "codeName": "Sun Valley",
                                          "launchDate": "2021-10-05",
                                          "description": "Initial Windows 11 release",
                                          "productId": "p1"
                                        }
                                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("ver1"))
                .andExpect(jsonPath("$.number").value("21H2"))
                .andExpect(jsonPath("$.codeName").value("Sun Valley"))
                .andExpect(jsonPath("$.launchDate").value("2021-10-05"))
                .andExpect(jsonPath("$.productId").value("p1"));
    }

    @Test
    void createVersionWithoutOptionalCodeNameReturnsCreated() throws Exception {
        Version saved = new Version();
        saved.setId("ver2");
        saved.setNumber("1.0");
        saved.setLaunchDate(LocalDate.of(2022, 1, 1));
        saved.setDescription("First release");
        saved.setProductId("p1");

        when(productRepository.existsById("p1")).thenReturn(true);
        when(versionRepository.save(any(Version.class))).thenReturn(saved);

        mockMvc.perform(post("/api/versions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                        {
                                          "number": "1.0",
                                          "launchDate": "2022-01-01",
                                          "description": "First release",
                                          "productId": "p1"
                                        }
                                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("ver2"))
                .andExpect(jsonPath("$.codeName").doesNotExist());
    }

    @Test
    void createVersionReturnsNotFoundWhenProductMissing() throws Exception {
        when(productRepository.existsById("missing")).thenReturn(false);

        mockMvc.perform(post("/api/versions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                        {
                                          "number": "1.0",
                                          "launchDate": "2022-01-01",
                                          "description": "First release",
                                          "productId": "missing"
                                        }
                                        """))
                .andExpect(status().isNotFound());
    }

    @Test
    void listVersionsByProductIdReturnsSorted() throws Exception {
        Version v = new Version();
        v.setId("ver1");
        v.setNumber("21H2");
        v.setLaunchDate(LocalDate.of(2021, 10, 5));
        v.setDescription("Initial Windows 11 release");
        v.setProductId("p1");
        when(versionRepository.findByProductIdOrderByLaunchDateAsc("p1")).thenReturn(List.of(v));

        mockMvc.perform(get("/api/versions").param("productId", "p1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].number").value("21H2"));
    }
}
