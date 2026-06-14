package com.aliyun.demo.recommendation.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import com.aliyun.demo.recommendation.agent.RecommendationAgent;
import com.aliyun.demo.recommendation.config.RecommendationProperties;
import com.aliyun.demo.recommendation.model.AgentRole;
import com.aliyun.demo.recommendation.model.AgentRunResult;
import com.aliyun.demo.recommendation.model.AgentTopology;
import com.aliyun.demo.recommendation.model.AgentTrace;
import com.aliyun.demo.recommendation.model.RecommendationRequest;
import com.aliyun.demo.recommendation.model.RecommendationResponse;
import org.springframework.core.annotation.AnnotationAwareOrderComparator;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;

@Service
public class RecommendationOrchestrator {

    private final RecommendationProperties properties;
    private final List<RecommendationAgent> agents;

    public RecommendationOrchestrator(RecommendationProperties properties, List<RecommendationAgent> agents) {
        this.properties = properties;
        this.agents = new ArrayList<>(agents);
        AnnotationAwareOrderComparator.sort(this.agents);
    }

    public RecommendationResponse recommend(RecommendationRequest request) {
        RecommendationSession session = new RecommendationSession(request, effectiveLimit(request.limit()));

        for (RecommendationAgent agent : agents) {
            Instant startedAt = Instant.now();
            long startedNanos = System.nanoTime();
            AgentRunResult result = agent.run(session);
            long latencyMs = Math.max(0, (System.nanoTime() - startedNanos) / 1_000_000);
            session.addTrace(new AgentTrace(
                    agent.name(),
                    agent.role(),
                    startedAt,
                    latencyMs,
                    result.summary(),
                    result.metrics(),
                    result.outputIds()
            ));
        }

        String traceId = request.traceId() == null || request.traceId().isBlank()
                ? UUID.randomUUID().toString()
                : request.traceId();

        return new RecommendationResponse(
                traceId,
                request.userId(),
                request.scenario(),
                Instant.now(),
                session.recommendations(),
                session.strategy(),
                session.explanation(),
                session.signals(),
                session.traces()
        );
    }

    public AgentTopology topology() {
        List<AgentTopology.Node> nodes = agents.stream()
                .sorted(Comparator.comparingInt(this::orderOf))
                .map(agent -> new AgentTopology.Node(orderOf(agent), agent.name(), agent.role(), agent.responsibility()))
                .toList();
        return new AgentTopology(nodes);
    }

    private int effectiveLimit(Integer requestedLimit) {
        int requested = requestedLimit == null ? properties.getDefaultLimit() : requestedLimit;
        return Math.max(1, Math.min(requested, properties.getMaxLimit()));
    }

    private int orderOf(RecommendationAgent agent) {
        Order order = agent.getClass().getAnnotation(Order.class);
        if (order == null) {
            return 0;
        }
        return order.value();
    }
}
