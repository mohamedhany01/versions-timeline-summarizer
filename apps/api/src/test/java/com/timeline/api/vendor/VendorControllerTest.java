package com.timeline.api.vendor;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.timeline.api.product.ProductRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(VendorController.class)
class VendorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private VendorRepository vendorRepository;

    @MockitoBean
    private ProductRepository productRepository;

    @Test
    void createVendorReturnsCreated() throws Exception {
        Vendor saved = new Vendor();
        saved.setId("v1");
        saved.setName("Microsoft");
        when(vendorRepository.save(any(Vendor.class))).thenReturn(saved);

        mockMvc.perform(post("/api/vendors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Microsoft\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("v1"))
                .andExpect(jsonPath("$.name").value("Microsoft"));
    }

    @Test
    void createVendorWithoutNameReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/vendors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void listVendorsReturnsAll() throws Exception {
        Vendor v = new Vendor();
        v.setId("v1");
        v.setName("Microsoft");
        when(vendorRepository.findAll()).thenReturn(List.of(v));

        mockMvc.perform(get("/api/vendors"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Microsoft"));
    }
}
