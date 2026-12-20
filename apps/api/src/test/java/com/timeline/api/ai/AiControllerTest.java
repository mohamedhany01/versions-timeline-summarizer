package com.timeline.api.ai;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AiController.class)
class AiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AiClient aiClient;

    @Test
    void helloUsesDefaultPromptWhenOmitted() throws Exception {
        when(aiClient.chat("You are a concise, helpful assistant.", AiController.DEFAULT_PROMPT))
                .thenReturn("Cairo.");

        mockMvc.perform(get("/api/ai/hello"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.prompt").value(AiController.DEFAULT_PROMPT))
                .andExpect(jsonPath("$.reply").value("Cairo."));
    }

    @Test
    void helloUsesCustomPromptWhenProvided() throws Exception {
        when(aiClient.chat("You are a concise, helpful assistant.", "Hi there")).thenReturn("Hello! How can I help?");

        mockMvc.perform(get("/api/ai/hello").param("prompt", "Hi there"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.prompt").value("Hi there"))
                .andExpect(jsonPath("$.reply").value("Hello! How can I help?"));
    }
}
