package com.timeline.api.version;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(VersionController.class)
class VersionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private VersionRepository versionRepository;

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
