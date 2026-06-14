package com.aliyun.demo.recommendation.agent;

import java.util.Map;

import com.aliyun.demo.recommendation.ai.AiTextGenerator;
import com.aliyun.demo.recommendation.model.AgentRole;
import com.aliyun.demo.recommendation.model.AgentRunResult;
import com.aliyun.demo.recommendation.model.ProductRecommendation;
import com.aliyun.demo.recommendation.service.RecommendationSession;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(50)
public class StrategyAgent implements RecommendationAgent {

    private final AiTextGenerator aiTextGenerator;

    public StrategyAgent(AiTextGenerator aiTextGenerator) {
        this.aiTextGenerator = aiTextGenerator;
    }

    @Override
    public String name() {
        return "strategy-agent";
    }

    @Override
    public AgentRole role() {
        return AgentRole.STRATEGY;
    }

    @Override
    public String responsibility() {
        return "Turns ranked products into a scenario-level recommendation strategy.";
    }

    @Override
    public AgentRunResult run(RecommendationSession session) {
        String topProducts = session.recommendations().stream()
                .map(ProductRecommendation::title)
                .limit(5)
                .toList()
                .toString();

        String fallback = "Prioritize " + session.userContext().segment()
                + " users in " + session.request().scenario()
                + " with a mix of affinity products, high-conversion items, and controlled exploration.";

        String strategy = aiTextGenerator.generate(
                "You are an e-commerce recommendation strategy agent. Return one concise strategy sentence.",
                "User context: " + session.userContext()
                        + "\nScenario: " + session.request().scenario()
                        + "\nTop products: " + topProducts
                        + "\nSignals: " + session.signals(),
                fallback
        );
        session.strategy(strategy);

        return AgentRunResult.of("Strategy generated",
                Map.of("aiEnabled", aiTextGenerator.enabled(), "scenario", session.request().scenario()),
                session.recommendations().stream().map(ProductRecommendation::productId).toList());
    }
}
