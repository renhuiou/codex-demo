package com.aliyun.demo.recommendation.model;

import java.math.BigDecimal;
import java.util.Set;

public record Product(
        String id,
        String title,
        String brand,
        String category,
        Set<String> tags,
        BigDecimal price,
        int inventory,
        double popularity,
        double conversionRate,
        double marginScore,
        Set<String> channels
) {

    public Product {
        tags = tags == null ? Set.of() : Set.copyOf(tags);
        channels = channels == null ? Set.of() : Set.copyOf(channels);
    }
}
