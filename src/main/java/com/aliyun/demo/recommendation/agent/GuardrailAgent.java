package com.aliyun.demo.recommendation.agent;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.aliyun.demo.recommendation.model.AgentRole;
import com.aliyun.demo.recommendation.model.AgentRunResult;
import com.aliyun.demo.recommendation.model.ProductRecommendation;
import com.aliyun.demo.recommendation.service.RecommendationSession;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(70)
public class GuardrailAgent implements RecommendationAgent {

    @Override
    public String name() {
        return "guardrail-agent";
    }

    @Override
    public AgentRole role() {
        return AgentRole.GUARDRAIL;
    }

    @Override
    public String responsibility() {
        return "Deduplicates and validates final recommendations before returning them.";
    }

    @Override
    public AgentRunResult run(RecommendationSession session) {
        Map<String, ProductRecommendation> deduplicated = new LinkedHashMap<>();
        for (ProductRecommendation recommendation : session.recommendations()) {
            if (recommendation.score() > 0.0) {
                deduplicated.putIfAbsent(recommendation.productId(), recommendation);
            }
        }

        List<ProductRecommendation> safeRecommendations = deduplicated.values().stream()
                .limit(session.limit())
                .toList();
        session.recommendations(safeRecommendations);
        session.putSignal("finalCount", safeRecommendations.size());

        return AgentRunResult.of("Guardrails passed for " + safeRecommendations.size() + " products",
                Map.of("finalCount", safeRecommendations.size()),
                safeRecommendations.stream().map(ProductRecommendation::productId).toList());
    }
}
