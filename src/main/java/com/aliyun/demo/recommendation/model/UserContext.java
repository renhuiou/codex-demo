package com.aliyun.demo.recommendation.model;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record UserContext(
        String userId,
        String segment,
        List<String> recentCategories,
        List<String> interests,
        Map<String, Integer> recentEvents,
        BigDecimal maxPrice,
        boolean coldStart
) {

    public UserContext {
        recentCategories = recentCategories == null ? List.of() : List.copyOf(recentCategories);
        interests = interests == null ? List.of() : List.copyOf(interests);
        recentEvents = recentEvents == null ? Map.of() : Map.copyOf(recentEvents);
    }
}
