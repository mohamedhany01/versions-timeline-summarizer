package com.timeline.api.product;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.timeline.api.vendor.VendorRepository;
import com.timeline.api.version.VersionRepository;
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
    private VendorRepository vendorRepository;

    @MockitoBean
    private VersionRepository versionRepository;

    @Test
    void createProductReturnsCreatedWhenVendorExists() throws Exception {
        Product saved = new Product();
        saved.setId("p1");
        saved.setName("Windows 11");
        saved.setVendorId("v1");

        when(vendorRepository.existsById("v1")).thenReturn(true);
        when(productRepository.save(any(Product.class))).thenReturn(saved);

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Windows 11\",\"vendorId\":\"v1\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("p1"))
                .andExpect(jsonPath("$.name").value("Windows 11"))
                .andExpect(jsonPath("$.vendorId").value("v1"));
    }

    @Test
    void createProductReturnsNotFoundWhenVendorMissing() throws Exception {
        when(vendorRepository.existsById("missing")).thenReturn(false);

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Windows 11\",\"vendorId\":\"missing\"}"))
                .andExpect(status().isNotFound());
    }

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
}
