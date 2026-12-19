package com.timeline.api.ai;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.langchain4j.model.anthropic.AnthropicChatModel;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import org.junit.jupiter.api.Test;

class AiConfigTest {

    private final AiConfig aiConfig = new AiConfig();

    @Test
    void createsOpenAiChatModelByDefault() {
        AiProperties properties = new AiProperties();

        ChatModel model = aiConfig.chatModel(properties);

        assertThat(model).isInstanceOf(OpenAiChatModel.class);
    }

    @Test
    void createsAnthropicChatModelWhenConfigured() {
        AiProperties properties = new AiProperties();
        properties.setProvider(AiProvider.ANTHROPIC);
        properties.setBaseUrl("");
        properties.setApiKey("test-anthropic-key");
        properties.setModelName("claude-3-5-haiku-latest");

        ChatModel model = aiConfig.chatModel(properties);

        assertThat(model).isInstanceOf(AnthropicChatModel.class);
    }

    @Test
    void throwsWhenApiKeyIsBlank() {
        AiProperties properties = new AiProperties();
        properties.setApiKey("   ");

        assertThatThrownBy(() -> aiConfig.chatModel(properties))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("ai.api-key");
    }
}
