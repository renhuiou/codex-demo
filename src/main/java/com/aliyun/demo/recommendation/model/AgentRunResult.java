package com.aliyun.demo.recommendation.model;

import java.util.List;
import java.util.Map;

public record AgentRunResult(
        String summary,
        Map<String, Object> metrics,
        List<String> outputIds
) {

    public AgentRunResult {
        metrics = metrics == null ? Map.of() : Map.copyOf(metrics);
        outputIds = outputIds == null ? List.of() : List.copyOf(outputIds);
    }

    public static AgentRunResult of(String summary, Map<String, Object> metrics, List<String> outputIds) {
        return new AgentRunResult(summary, metrics, outputIds);
    }
}
