package com.aliyun.demo.recommendation.model;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record RecommendationResponse(
        String traceId,
        String userId,
        String scenario,
        Instant generatedAt,
        List<ProductRecommendation> recommendations,
        String strategy,
        String explanation,
        Map<String, Object> signals,
        List<AgentTrace> traces
) {

    public RecommendationResponse {
        recommendations = recommendations == null ? List.of() : List.copyOf(recommendations);
        signals = signals == null ? Map.of() : Map.copyOf(signals);
        traces = traces == null ? List.of() : List.copyOf(traces);
    }
}
