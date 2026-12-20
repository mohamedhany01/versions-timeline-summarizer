package com.timeline.api.ai;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** Configuration properties for connecting to a local or 3rd-party LLM provider. */
@Getter
@Setter
@ConfigurationProperties(prefix = "ai")
public class AiProperties {

    private AiProvider provider = AiProvider.OPENAI;
    private String baseUrl = "http://127.0.0.1:18090/v1";
    private String apiKey = "not-needed";
    private String modelName = "qwen4-35b-a3b";
    private double temperature = 0.2;
    private long timeoutSeconds = 120;
    private int maxVersions = 30;
}
