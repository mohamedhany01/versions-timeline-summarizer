package com.timeline.api.ai;

import dev.langchain4j.model.anthropic.AnthropicChatModel;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import java.time.Duration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Configures the active LangChain4j {@link ChatModel} bean based on {@link AiProperties}. */
@Configuration
@EnableConfigurationProperties(AiProperties.class)
public class AiConfig {

    @Bean
    public ChatModel chatModel(AiProperties properties) {
        Duration timeout = Duration.ofSeconds(properties.getTimeoutSeconds());

        return switch (properties.getProvider()) {
            case OPENAI -> buildOpenAiModel(properties, timeout);
            case ANTHROPIC -> buildAnthropicModel(properties, timeout);
        };
    }

    private ChatModel buildOpenAiModel(AiProperties properties, Duration timeout) {
        OpenAiChatModel.OpenAiChatModelBuilder builder = OpenAiChatModel.builder()
                .apiKey(requireNonBlank(properties.getApiKey(), "ai.api-key"))
                .modelName(requireNonBlank(properties.getModelName(), "ai.model-name"))
                .temperature(properties.getTemperature())
                .timeout(timeout);

        if (properties.getBaseUrl() != null && !properties.getBaseUrl().isBlank()) {
            builder.baseUrl(properties.getBaseUrl());
        }
        return builder.build();
    }

    private ChatModel buildAnthropicModel(AiProperties properties, Duration timeout) {
        AnthropicChatModel.AnthropicChatModelBuilder builder = AnthropicChatModel.builder()
                .apiKey(requireNonBlank(properties.getApiKey(), "ai.api-key"))
                .modelName(requireNonBlank(properties.getModelName(), "ai.model-name"))
                .temperature(properties.getTemperature())
                .timeout(timeout);

        if (properties.getBaseUrl() != null && !properties.getBaseUrl().isBlank()) {
            builder.baseUrl(properties.getBaseUrl());
        }
        return builder.build();
    }

    private String requireNonBlank(String value, String propertyName) {
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing required AI configuration property: " + propertyName);
        }
        return value;
    }
}
