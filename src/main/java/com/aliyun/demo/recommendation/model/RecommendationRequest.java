package com.aliyun.demo.recommendation.model;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record RecommendationRequest(
        @NotBlank String userId,
        String scenario,
        String channel,
        @Min(1) @Max(50) Integer limit,
        List<String> preferredCategories,
        List<String> preferredTags,
        Map<String, Integer> recentEvents,
        BigDecimal maxPrice,
        String traceId
) {

    public RecommendationRequest {
        scenario = defaultIfBlank(scenario, "homepage");
        channel = defaultIfBlank(channel, "app");
        preferredCategories = preferredCategories == null ? List.of() : List.copyOf(preferredCategories);
        preferredTags = preferredTags == null ? List.of() : List.copyOf(preferredTags);
        recentEvents = recentEvents == null ? Map.of() : Map.copyOf(recentEvents);
    }

    private static String defaultIfBlank(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }
}
