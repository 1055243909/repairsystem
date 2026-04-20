package com.community.repairsystem.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "ai.qwen")
public class AiQwenProperties {
    private String apiKey;
    private String modelName = "qwen-plus";
    private String baseUrl = "https://dashscope.aliyuncs.com/compatible-mode/v1";
}



