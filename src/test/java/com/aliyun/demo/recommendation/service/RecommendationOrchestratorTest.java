package com.aliyun.demo.recommendation.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import com.aliyun.demo.recommendation.agent.AgentScopeSignalAgent;
import com.aliyun.demo.recommendation.agent.CandidateRecallAgent;
import com.aliyun.demo.recommendation.agent.ExplainabilityAgent;
import com.aliyun.demo.recommendation.agent.GuardrailAgent;
import com.aliyun.demo.recommendation.agent.RankingAgent;
import com.aliyun.demo.recommendation.agent.RecommendationAgent;
import com.aliyun.demo.recommendation.agent.StrategyAgent;
import com.aliyun.demo.recommendation.agent.UserProfileAgent;
import com.aliyun.demo.recommendation.agentscope.NoopAgentScopeClient;
import com.aliyun.demo.recommendation.ai.DeterministicTextGenerator;
import com.aliyun.demo.recommendation.config.RecommendationProperties;
import com.aliyun.demo.recommendation.model.RecommendationRequest;
import com.aliyun.demo.recommendation.model.RecommendationResponse;
import org.junit.jupiter.api.Test;

class RecommendationOrchestratorTest {

    @Test
    void orchestratesRecommendationAgents() {
        RecommendationProperties properties = new RecommendationProperties();
        List<RecommendationAgent> agents = List.of(
                new UserProfileAgent(new ProfileService()),
                new CandidateRecallAgent(new CatalogService()),
                new AgentScopeSignalAgent(new NoopAgentScopeClient()),
                new RankingAgent(),
                new StrategyAgent(new DeterministicTextGenerator()),
                new ExplainabilityAgent(new DeterministicTextGenerator()),
                new GuardrailAgent()
        );
        RecommendationOrchestrator orchestrator = new RecommendationOrchestrator(properties, agents);

        RecommendationRequest request = new RecommendationRequest(
                "vip-001",
                "homepage",
                "app",
                5,
                List.of("electronics"),
                List.of("fitness"),
                Map.of("cart_fitness", 1),
                BigDecimal.valueOf(1500),
                "trace-test"
        );

        RecommendationResponse response = orchestrator.recommend(request);

        assertThat(response.traceId()).isEqualTo("trace-test");
        assertThat(response.recommendations()).hasSizeLessThanOrEqualTo(5).isNotEmpty();
        assertThat(response.traces()).hasSize(7);
        assertThat(response.signals()).containsKeys("segment", "finalCount");
    }
}
