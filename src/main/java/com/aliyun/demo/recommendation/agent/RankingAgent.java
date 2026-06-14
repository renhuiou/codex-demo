package com.aliyun.demo.recommendation.agent;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.aliyun.demo.recommendation.model.AgentRole;
import com.aliyun.demo.recommendation.model.AgentRunResult;
import com.aliyun.demo.recommendation.model.Product;
import com.aliyun.demo.recommendation.model.ProductCandidate;
import com.aliyun.demo.recommendation.model.ProductRecommendation;
import com.aliyun.demo.recommendation.model.UserContext;
import com.aliyun.demo.recommendation.service.RecommendationSession;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(40)
public class RankingAgent implements RecommendationAgent {

    @Override
    public String name() {
        return "ranking-agent";
    }

    @Override
    public AgentRole role() {
        return AgentRole.RANKING;
    }

    @Override
    public String responsibility() {
        return "Scores candidates with profile affinity, conversion, margin, price, inventory, and exploration signals.";
    }

    @Override
    public AgentRunResult run(RecommendationSession session) {
        UserContext context = session.userContext();
        double explorationBoost = signalAsDouble(session.signals().get("explorationBoost"));

        List<ProductCandidate> rankedCandidates = session.candidates().stream()
                .map(candidate -> score(candidate.product(), context, explorationBoost))
                .sorted(Comparator.comparingDouble(ProductCandidate::score).reversed())
                .toList();

        List<ProductRecommendation> recommendations = rankedCandidates.stream()
                .limit(session.limit())
                .map(this::toRecommendation)
                .toList();

        session.candidates(rankedCandidates);
        session.recommendations(recommendations);

        return AgentRunResult.of("Ranked top " + recommendations.size() + " products",
                Map.of("rankedCandidateCount", rankedCandidates.size(), "limit", session.limit()),
                recommendations.stream().map(ProductRecommendation::productId).toList());
    }

    private ProductCandidate score(Product product, UserContext context, double explorationBoost) {
        List<String> reasons = new ArrayList<>();
        Set<String> badges = new LinkedHashSet<>();

        double score = product.popularity() * 0.28
                + product.conversionRate() * 0.22
                + product.marginScore() * 0.12;

        if (context.recentCategories().contains(product.category())) {
            score += 0.22;
            reasons.add("category affinity");
            badges.add("for-you");
        }

        long matchedTags = product.tags().stream().filter(context.interests()::contains).count();
        if (matchedTags > 0) {
            score += Math.min(0.18, matchedTags * 0.06);
            reasons.add("intent tag match");
            badges.add("intent-match");
        }

        BigDecimal valueThreshold = context.maxPrice().multiply(BigDecimal.valueOf(0.65));
        if (product.price().compareTo(valueThreshold) <= 0) {
            score += 0.06;
            reasons.add("good price fit");
            badges.add("value");
        }

        if (product.inventory() >= 150) {
            score += 0.04;
            badges.add("in-stock");
        }
        else if (product.inventory() <= 20) {
            score -= 0.04;
            badges.add("low-stock");
        }

        if (!context.recentCategories().contains(product.category())) {
            score += explorationBoost;
        }

        if (reasons.isEmpty()) {
            reasons.add(context.coldStart() ? "popular cold-start product" : "balanced catalog choice");
        }

        return new ProductCandidate(product, round(score), reasons, badges);
    }

    private ProductRecommendation toRecommendation(ProductCandidate candidate) {
        Product product = candidate.product();
        return new ProductRecommendation(
                product.id(),
                product.title(),
                product.brand(),
                product.category(),
                product.price(),
                candidate.score(),
                List.copyOf(candidate.badges()),
                String.join(", ", candidate.reasons())
        );
    }

    private double signalAsDouble(Object value) {
        if (value instanceof Number number) {
            return number.doubleValue();
        }
        return 0.0;
    }

    private double round(double value) {
        return BigDecimal.valueOf(value).setScale(4, RoundingMode.HALF_UP).doubleValue();
    }
}
