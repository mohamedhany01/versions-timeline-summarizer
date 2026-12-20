package com.timeline.api.ai;

import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Minimal AI endpoints to verify LLM connectivity. */
@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiController {

    private static final String SYSTEM_PROMPT = "You are a concise, helpful assistant.";
    private static final String DEFAULT_PROMPT = "What is capital of Egypt?";

    private final AiClient aiClient;

    @GetMapping("/hello")
    public Map<String, String> hello(@RequestParam(required = false) String prompt) {
        String effectivePrompt = (prompt == null || prompt.isBlank()) ? DEFAULT_PROMPT : prompt;
        String reply = aiClient.chat(SYSTEM_PROMPT, effectivePrompt);
        return Map.of("prompt", effectivePrompt, "reply", reply);
    }
}
