package com.aliyun.demo.recommendation.model;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record AgentTrace(
        String agentName,
        AgentRole role,
        Instant startedAt,
        long latencyMs,
        String summary,
        Map<String, Object> metrics,
        List<String> outputIds
) {

    public AgentTrace {
        metrics = metrics == null ? Map.of() : Map.copyOf(metrics);
        outputIds = outputIds == null ? List.of() : List.copyOf(outputIds);
    }
}
