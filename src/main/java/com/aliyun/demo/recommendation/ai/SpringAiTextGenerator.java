package com.aliyun.demo.recommendation.ai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnBean(ChatClient.Builder.class)
@ConditionalOnProperty(prefix = "recommendation.ai", name = "enabled", havingValue = "true")
public class SpringAiTextGenerator implements AiTextGenerator {

    private final ChatClient chatClient;

    public SpringAiTextGenerator(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @Override
    public String generate(String systemPrompt, String userPrompt, String fallback) {
        try {
            String content = chatClient.prompt()
                    .system(systemPrompt)
                    .user(userPrompt)
                    .call()
                    .content();
            return content == null || content.isBlank() ? fallback : content.trim();
        }
        catch (RuntimeException ex) {
            return fallback;
        }
    }

    @Override
    public boolean enabled() {
        return true;
    }
}
