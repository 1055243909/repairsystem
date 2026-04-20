package com.community.repairsystem.config;

import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.chat.StreamingChatLanguageModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiStreamingChatModel;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(AiQwenProperties.class)
public class AiModelConfig {

    @Bean
    public ChatLanguageModel chatLanguageModel(AiQwenProperties properties) {
        if (properties.getApiKey() == null || properties.getApiKey().trim().isEmpty()) {
            throw new IllegalStateException("AI 通义千问 API Key 未配置，请设置环境变量 AI_QWEN_API_KEY");
        }

        return OpenAiChatModel.builder()
                .baseUrl(properties.getBaseUrl())
                .apiKey(properties.getApiKey())
                .modelName(properties.getModelName())
                .temperature(0.2)
                .build();
    }

    @Bean
    public StreamingChatLanguageModel streamingChatLanguageModel(AiQwenProperties properties) {
        if (properties.getApiKey() == null || properties.getApiKey().trim().isEmpty()) {
            throw new IllegalStateException("AI 通义千问 API Key 未配置，请设置环境变量 AI_QWEN_API_KEY");
        }

        return OpenAiStreamingChatModel.builder()
                .baseUrl(properties.getBaseUrl())
                .apiKey(properties.getApiKey())
                .modelName(properties.getModelName())
                .temperature(0.2)
                .build();
    }
}


