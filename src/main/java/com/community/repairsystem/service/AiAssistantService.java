package com.community.repairsystem.service;

import com.community.repairsystem.dto.AiChatRequest;
import com.community.repairsystem.entity.Faq;
import com.community.repairsystem.repository.FaqRepository;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.chat.StreamingChatLanguageModel;
import dev.langchain4j.model.StreamingResponseHandler;
import dev.langchain4j.model.output.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import java.util.stream.Collectors;

@Service
public class AiAssistantService {

    private final ChatLanguageModel chatLanguageModel;
    private final StreamingChatLanguageModel streamingChatLanguageModel;
    private final FaqRepository faqRepository;

    @Autowired
    public AiAssistantService(ChatLanguageModel chatLanguageModel,
                              StreamingChatLanguageModel streamingChatLanguageModel,
                              FaqRepository faqRepository) {
        this.chatLanguageModel = chatLanguageModel;
        this.streamingChatLanguageModel = streamingChatLanguageModel;
        this.faqRepository = faqRepository;
    }

    public String chat(AiChatRequest request) {
        return generateReply(request);
    }

    public void streamChat(AiChatRequest request, Consumer<String> tokenConsumer) {
        if (request == null || request.getMessage() == null || request.getMessage().trim().isEmpty()) {
            throw new IllegalArgumentException("请输入要咨询的问题");
        }

        String prompt = buildPrompt(request);
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<RuntimeException> errorRef = new AtomicReference<>();

        streamingChatLanguageModel.generate(prompt, new StreamingResponseHandler<AiMessage>() {
            @Override
            public void onNext(String token) {
                tokenConsumer.accept(token);
            }

            @Override
            public void onComplete(Response<AiMessage> response) {
                latch.countDown();
            }

            @Override
            public void onError(Throwable error) {
                errorRef.set(new IllegalStateException("AI 助手调用失败，请检查通义千问配置或网络连接: " + error.getMessage(), error));
                latch.countDown();
            }
        });

        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("AI 助手流式输出被中断", e);
        }

        if (errorRef.get() != null) {
            throw errorRef.get();
        }
    }

    private String generateReply(AiChatRequest request) {
        if (request == null || request.getMessage() == null || request.getMessage().trim().isEmpty()) {
            throw new IllegalArgumentException("请输入要咨询的问题");
        }

        try {
            return chatLanguageModel.generate(buildPrompt(request));
        } catch (Exception e) {
            throw new IllegalStateException("AI 助手调用失败，请检查通义千问配置或网络连接: " + e.getMessage(), e);
        }
    }

    private String buildPrompt(AiChatRequest request) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("你是社区报修系统的AI助手，主要帮助居民、维修工和管理员回答报修、通知、论坛、个人信息、常见问题相关咨询。\n");
        prompt.append("请始终使用中文回答，内容要简洁、明确、实用。\n");
        prompt.append("如果用户问的是社区报修业务，请给出可执行步骤；如果信息不足，请说明还需要哪些信息。\n");
        prompt.append("不要编造系统里不存在的功能。\n\n");

        if (request.getUserRole() != null || request.getUserName() != null) {
            prompt.append("用户信息：");
            if (request.getUserName() != null) {
                prompt.append("姓名=").append(request.getUserName()).append("；");
            }
            if (request.getUserRole() != null) {
                prompt.append("角色=").append(request.getUserRole()).append("；");
            }
            prompt.append("\n\n");
        }

        String faqContext = buildFaqContext(request.getMessage().trim());
        if (!faqContext.isBlank()) {
            prompt.append("以下是系统常见问题知识库检索结果，请优先参考这些内容回答：\n");
            prompt.append(faqContext).append("\n\n");
        }

        prompt.append("用户问题：").append(request.getMessage().trim());
        return prompt.toString();
    }

    private String buildFaqContext(String question) {
        List<Faq> faqs = faqRepository.findByIsActiveTrueOrderBySortOrderAscUpdateTimeDesc();
        if (faqs.isEmpty()) {
            return "";
        }

        List<String> tokens = extractTokens(question);
        List<FaqScore> scored = new ArrayList<>();
        for (Faq faq : faqs) {
            int score = scoreFaq(question, tokens, faq);
            if (score > 0) {
                scored.add(new FaqScore(faq, score));
            }
        }

        List<Faq> selected = scored.stream()
                .sorted(Comparator.comparingInt(FaqScore::score).reversed()
                        .thenComparing(item -> item.faq().getSortOrder() == null ? Integer.MAX_VALUE : item.faq().getSortOrder()))
                .limit(5)
                .map(FaqScore::faq)
                .collect(Collectors.toList());

        if (selected.isEmpty()) {
            selected = faqs.stream()
                    .sorted(Comparator.comparingInt((Faq faq) -> faq.getSortOrder() == null ? Integer.MAX_VALUE : faq.getSortOrder()))
                    .limit(3)
                    .collect(Collectors.toList());
        }

        StringBuilder context = new StringBuilder();
        for (int i = 0; i < selected.size(); i++) {
            Faq faq = selected.get(i);
            context.append(i + 1)
                    .append(". 问题：").append(faq.getQuestion())
                    .append("\n   解答：").append(faq.getAnswer())
                    .append("\n");
        }
        return context.toString().trim();
    }

    private int scoreFaq(String question, List<String> tokens, Faq faq) {
        String faqQuestion = faq.getQuestion() == null ? "" : faq.getQuestion();
        String faqAnswer = faq.getAnswer() == null ? "" : faq.getAnswer();
        String combined = faqQuestion + faqAnswer;

        int score = 0;
        if (!question.isBlank() && combined.contains(question)) {
            score += 12;
        }
        for (String token : tokens) {
            if (combined.contains(token)) {
                score += Math.max(2, token.length());
            }
        }
        return score;
    }

    private List<String> extractTokens(String text) {
        if (text == null || text.isBlank()) {
            return List.of();
        }
        return List.of(text.split("[\\s,，。！？；;、/]+"))
                .stream()
                .map(String::trim)
                .filter(token -> token.length() >= 2)
                .distinct()
                .collect(Collectors.toList());
    }

    private record FaqScore(Faq faq, int score) {
    }
}

