package com.timeline.api.ai;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.response.ChatResponse;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class AiClientTest {

    @Test
    void chatSendsSystemAndUserMessagesAndStripsThinkBlocks() {
        ChatModel chatModel = mock(ChatModel.class);
        ChatResponse response = ChatResponse.builder()
                .aiMessage(AiMessage.from("<think>internal reasoning</think>\nSummary of versions."))
                .build();
        when(chatModel.chat(any(ChatMessage[].class))).thenReturn(response);

        AiClient aiClient = new AiClient(chatModel);
        String result = aiClient.chat("You are a summarizer.", "Summarize Windows 11.");

        assertThat(result).isEqualTo("Summary of versions.");

        ArgumentCaptor<ChatMessage> systemCaptor = ArgumentCaptor.forClass(ChatMessage.class);
        ArgumentCaptor<ChatMessage> userCaptor = ArgumentCaptor.forClass(ChatMessage.class);
        verify(chatModel).chat(systemCaptor.capture(), userCaptor.capture());
        assertThat(systemCaptor.getValue()).isInstanceOf(SystemMessage.class);
        assertThat(userCaptor.getValue()).isInstanceOf(UserMessage.class);
    }
}
