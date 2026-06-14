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
@Order(60)
public class ExplainabilityAgent implements RecommendationAgent {

    private final AiTextGenerator aiTextGenerator;

    public ExplainabilityAgent(AiTextGenerator aiTextGenerator) {
        this.aiTextGenerator = aiTextGenerator;
    }

    @Override
    public String name() {
        return "explainability-agent";
    }

    @Override
    public AgentRole role() {
        return AgentRole.EXPLANATION;
    }

    @Override
    public String responsibility() {
        return "Explains why this recommendation set was produced for operators and downstream UI.";
    }

    @Override
    public AgentRunResult run(RecommendationSession session) {
        String compactList = session.recommendations().stream()
                .map(item -> item.title() + "(" + item.reason() + ")")
                .limit(5)
                .toList()
                .toString();
        String fallback = "The list combines user affinity, price fit, conversion likelihood, inventory safety, and exploration.";

        String explanation = aiTextGenerator.generate(
                "You are an explainability agent for e-commerce recommendations. Return one concise explanation.",
                "User segment: " + session.userContext().segment()
                        + "\nRecommendations: " + compactList
                        + "\nStrategy: " + session.strategy(),
                fallback
        );
        session.explanation(explanation);

        return AgentRunResult.of("Explanation generated",
                Map.of("aiEnabled", aiTextGenerator.enabled()),
                session.recommendations().stream().map(ProductRecommendation::productId).toList());
    }
}
