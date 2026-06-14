package com.aliyun.demo.recommendation.ai;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "recommendation.ai", name = "enabled", havingValue = "false",
        matchIfMissing = true)
public class DeterministicTextGenerator implements AiTextGenerator {

    @Override
    public String generate(String systemPrompt, String userPrompt, String fallback) {
        return fallback;
    }

    @Override
    public boolean enabled() {
        return false;
    }
}
