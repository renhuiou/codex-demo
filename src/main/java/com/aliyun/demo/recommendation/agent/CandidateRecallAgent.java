package com.aliyun.demo.recommendation.agent;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

import com.aliyun.demo.recommendation.model.AgentRole;
import com.aliyun.demo.recommendation.model.AgentRunResult;
import com.aliyun.demo.recommendation.model.Product;
import com.aliyun.demo.recommendation.model.ProductCandidate;
import com.aliyun.demo.recommendation.model.UserContext;
import com.aliyun.demo.recommendation.service.CatalogService;
import com.aliyun.demo.recommendation.service.RecommendationSession;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(20)
public class CandidateRecallAgent implements RecommendationAgent {

    private final CatalogService catalogService;

    public CandidateRecallAgent(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @Override
    public String name() {
        return "candidate-recall-agent";
    }

    @Override
    public AgentRole role() {
        return AgentRole.RECALL;
    }

    @Override
    public String responsibility() {
        return "Recalls sellable products that match channel, price, category, and intent signals.";
    }

    @Override
    public AgentRunResult run(RecommendationSession session) {
        UserContext context = session.userContext();
        int recallSize = Math.max(session.limit() * 3, session.limit() + 4);

        List<ProductCandidate> candidates = catalogService.findAll().stream()
                .filter(product -> product.inventory() > 0)
                .filter(product -> product.channels().contains(session.request().channel()))
                .filter(product -> product.price().compareTo(context.maxPrice()) <= 0)
                .filter(product -> context.coldStart() || matchesProfile(product, context) || product.popularity() >= 0.78)
                .sorted(Comparator.comparingDouble(Product::popularity).reversed())
                .limit(recallSize)
                .map(ProductCandidate::new)
                .toList();

        session.candidates(candidates);
        return AgentRunResult.of("Recalled " + candidates.size() + " candidates",
                Map.of("recallSize", candidates.size(), "channel", session.request().channel()),
                candidates.stream().map(candidate -> candidate.product().id()).toList());
    }

    private boolean matchesProfile(Product product, UserContext context) {
        return context.recentCategories().contains(product.category())
                || product.tags().stream().anyMatch(context.interests()::contains);
    }
}
