package com.aliyun.demo.recommendation.agentscope;

import java.util.Map;

public record AgentScopeSignals(
        String affinity,
        double explorationBoost,
        Map<String, Object> signals
) {

    public AgentScopeSignals {
        affinity = affinity == null || affinity.isBlank() ? "disabled" : affinity;
        signals = signals == null ? Map.of() : Map.copyOf(signals);
    }

    public static AgentScopeSignals disabled() {
        return new AgentScopeSignals("disabled", 0.0, Map.of("enabled", false));
    }
}
