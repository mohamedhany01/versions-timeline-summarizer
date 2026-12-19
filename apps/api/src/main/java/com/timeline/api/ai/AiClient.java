package com.timeline.api.ai;

import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.response.ChatResponse;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** Thin wrapper around {@link ChatModel} for sending system + user prompts. */
@Service
@RequiredArgsConstructor
public class AiClient {

    private static final Pattern THINK_BLOCK_PATTERN =
            Pattern.compile("<think>.*?</think>", Pattern.DOTALL | Pattern.CASE_INSENSITIVE);

    private final ChatModel chatModel;

    /**
     * Sends a system instruction and user prompt to the configured LLM and returns the cleaned reply.
     */
    public String chat(String systemPrompt, String userPrompt) {
        ChatResponse response = chatModel.chat(SystemMessage.from(systemPrompt), UserMessage.from(userPrompt));
        String content = response.aiMessage() != null ? response.aiMessage().text() : "";
        return stripThinkingBlocks(content);
    }

    static String stripThinkingBlocks(String text) {
        if (text == null) {
            return "";
        }
        return THINK_BLOCK_PATTERN.matcher(text).replaceAll("").trim();
    }
}
