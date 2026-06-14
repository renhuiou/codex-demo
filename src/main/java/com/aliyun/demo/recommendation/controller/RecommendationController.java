package com.aliyun.demo.recommendation.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import com.aliyun.demo.recommendation.model.AgentTopology;
import com.aliyun.demo.recommendation.model.Product;
import com.aliyun.demo.recommendation.model.RecommendationRequest;
import com.aliyun.demo.recommendation.model.RecommendationResponse;
import com.aliyun.demo.recommendation.service.CatalogService;
import com.aliyun.demo.recommendation.service.RecommendationOrchestrator;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class RecommendationController {

    private final RecommendationOrchestrator orchestrator;
    private final CatalogService catalogService;

    public RecommendationController(RecommendationOrchestrator orchestrator, CatalogService catalogService) {
        this.orchestrator = orchestrator;
        this.catalogService = catalogService;
    }

    @PostMapping("/recommendations")
    public RecommendationResponse recommend(@Valid @RequestBody RecommendationRequest request) {
        return orchestrator.recommend(request);
    }

    @GetMapping("/recommendations/demo")
    public RecommendationResponse demo(
            @RequestParam(defaultValue = "vip-001") String userId,
            @RequestParam(defaultValue = "homepage") String scenario,
            @RequestParam(defaultValue = "6") Integer limit
    ) {
        RecommendationRequest request = new RecommendationRequest(
                userId,
                scenario,
                "app",
                limit,
                List.of("electronics", "sports"),
                List.of("fitness", "commute"),
                Map.of("cart_fitness", 2, "view_commute", 4),
                BigDecimal.valueOf(1500),
                null
        );
        return orchestrator.recommend(request);
    }

    @GetMapping("/agents/topology")
    public AgentTopology topology() {
        return orchestrator.topology();
    }

    @GetMapping("/catalog")
    public List<Product> catalog() {
        return catalogService.findAll();
    }
}
