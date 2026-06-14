package com.aliyun.demo.recommendation.ai;

public interface AiTextGenerator {

    String generate(String systemPrompt, String userPrompt, String fallback);

    boolean enabled();
}
