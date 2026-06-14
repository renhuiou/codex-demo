package com.aliyun.demo.recommendation.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.aliyun.demo.recommendation.model.AgentTrace;
import com.aliyun.demo.recommendation.model.ProductCandidate;
import com.aliyun.demo.recommendation.model.ProductRecommendation;
import com.aliyun.demo.recommendation.model.RecommendationRequest;
import com.aliyun.demo.recommendation.model.UserContext;

public class RecommendationSession {

    private final RecommendationRequest request;
    private final int limit;
    private UserContext userContext;
    private List<ProductCandidate> candidates = new ArrayList<>();
    private List<ProductRecommendation> recommendations = new ArrayList<>();
    private String strategy = "Use deterministic ranking until AI strategy is enabled.";
    private String explanation = "Recommendations are based on profile, catalog affinity, stock, and score.";
    private final Map<String, Object> signals = new HashMap<>();
    private final List<AgentTrace> traces = new ArrayList<>();

    public RecommendationSession(RecommendationRequest request, int limit) {
        this.request = request;
        this.limit = limit;
    }

    public RecommendationRequest request() {
        return request;
    }

    public int limit() {
        return limit;
    }

    public UserContext userContext() {
        return userContext;
    }

    public void userContext(UserContext userContext) {
        this.userContext = userContext;
    }

    public List<ProductCandidate> candidates() {
        return candidates;
    }

    public void candidates(List<ProductCandidate> candidates) {
        this.candidates = new ArrayList<>(candidates);
    }

    public List<ProductRecommendation> recommendations() {
        return recommendations;
    }

    public void recommendations(List<ProductRecommendation> recommendations) {
        this.recommendations = new ArrayList<>(recommendations);
    }

    public String strategy() {
        return strategy;
    }

    public void strategy(String strategy) {
        this.strategy = strategy;
    }

    public String explanation() {
        return explanation;
    }

    public void explanation(String explanation) {
        this.explanation = explanation;
    }

    public Map<String, Object> signals() {
        return signals;
    }

    public void putSignal(String key, Object value) {
        this.signals.put(key, value);
    }

    public List<AgentTrace> traces() {
        return traces;
    }

    public void addTrace(AgentTrace trace) {
        traces.add(trace);
    }
}
