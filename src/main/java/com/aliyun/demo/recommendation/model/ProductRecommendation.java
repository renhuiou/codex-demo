package com.aliyun.demo.recommendation.model;

import java.math.BigDecimal;
import java.util.List;

public record ProductRecommendation(
        String productId,
        String title,
        String brand,
        String category,
        BigDecimal price,
        double score,
        List<String> badges,
        String reason
) {

    public ProductRecommendation {
        badges = badges == null ? List.of() : List.copyOf(badges);
    }
}
