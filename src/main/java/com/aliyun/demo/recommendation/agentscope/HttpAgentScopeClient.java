package com.aliyun.demo.recommendation.agentscope;

import java.util.List;
import java.util.Map;

import com.aliyun.demo.recommendation.config.RecommendationProperties;
import com.aliyun.demo.recommendation.model.ProductCandidate;
import com.aliyun.demo.recommendation.model.UserContext;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@ConditionalOnProperty(prefix = "recommendation.agentscope", name = "enabled", havingValue = "true")
public class HttpAgentScopeClient implements AgentScopeClient {

    private final RestClient restClient;

    public HttpAgentScopeClient(RestClient.Builder builder, RecommendationProperties properties) {
        this.restClient = builder
                .baseUrl(properties.getAgentscope().getBaseUrl())
                .build();
    }

    @Override
    public AgentScopeSignals enrich(UserContext userContext, List<ProductCandidate> candidates) {
        try {
            AgentScopeSignals response = restClient.post()
                    .uri("/v1/recommendation/signals")
                    .body(new AgentScopeRequest(userContext, candidates.stream()
                            .map(candidate -> candidate.product().id())
                            .toList()))
                    .retrieve()
                    .body(AgentScopeSignals.class);
            return response == null ? AgentScopeSignals.disabled() : response;
        }
        catch (RuntimeException ex) {
            return new AgentScopeSignals("unavailable", 0.0, Map.of("error", ex.getClass().getSimpleName()));
        }
    }

    private record AgentScopeRequest(UserContext userContext, List<String> candidates) {
    }
}
