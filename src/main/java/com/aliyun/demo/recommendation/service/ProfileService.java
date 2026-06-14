package com.aliyun.demo.recommendation.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.aliyun.demo.recommendation.model.RecommendationRequest;
import com.aliyun.demo.recommendation.model.UserContext;
import org.springframework.stereotype.Service;

@Service
public class ProfileService {

    private static final Map<String, List<String>> KNOWN_CATEGORY_PROFILES = Map.of(
            "vip-001", List.of("electronics", "sports", "beauty"),
            "home-keeper", List.of("home", "grocery", "beauty"),
            "runner-88", List.of("sports", "fashion", "electronics")
    );

    public UserContext buildContext(RecommendationRequest request) {
        Set<String> categories = new LinkedHashSet<>(request.preferredCategories());
        categories.addAll(KNOWN_CATEGORY_PROFILES.getOrDefault(request.userId(), List.of()));

        Set<String> interests = new LinkedHashSet<>(request.preferredTags());
        interests.addAll(tagsFromEvents(request.recentEvents()));

        boolean coldStart = categories.isEmpty() && interests.isEmpty();
        String segment = coldStart ? "new-user" : request.userId().startsWith("vip") ? "vip" : "active";
        BigDecimal maxPrice = request.maxPrice() == null ? defaultMaxPrice(segment) : request.maxPrice();

        return new UserContext(
                request.userId(),
                segment,
                new ArrayList<>(categories),
                new ArrayList<>(interests),
                request.recentEvents(),
                maxPrice,
                coldStart
        );
    }

    private List<String> tagsFromEvents(Map<String, Integer> events) {
        if (events.isEmpty()) {
            return List.of();
        }
        List<String> tags = new ArrayList<>();
        events.forEach((name, count) -> {
            if (count <= 0) {
                return;
            }
            if (name.contains("cart")) {
                tags.add("high-intent");
            }
            if (name.contains("gift")) {
                tags.add("gift");
            }
            if (name.contains("fitness")) {
                tags.add("fitness");
            }
            if (name.contains("commute")) {
                tags.add("commute");
            }
        });
        return tags;
    }

    private BigDecimal defaultMaxPrice(String segment) {
        return switch (segment) {
            case "vip" -> BigDecimal.valueOf(1500);
            case "active" -> BigDecimal.valueOf(900);
            default -> BigDecimal.valueOf(500);
        };
    }
}
