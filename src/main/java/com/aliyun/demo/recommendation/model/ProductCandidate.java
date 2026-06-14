package com.aliyun.demo.recommendation.model;

import java.util.List;
import java.util.Set;

public record ProductCandidate(
        Product product,
        double score,
        List<String> reasons,
        Set<String> badges
) {

    public ProductCandidate(Product product) {
        this(product, 0.0, List.of(), Set.of());
    }

    public ProductCandidate {
        reasons = reasons == null ? List.of() : List.copyOf(reasons);
        badges = badges == null ? Set.of() : Set.copyOf(badges);
    }

    public ProductCandidate withScore(double nextScore, List<String> nextReasons, Set<String> nextBadges) {
        return new ProductCandidate(product, nextScore, nextReasons, nextBadges);
    }
}
