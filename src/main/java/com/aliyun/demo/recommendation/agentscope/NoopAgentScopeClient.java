package com.aliyun.demo.recommendation.agentscope;

import java.util.List;

import com.aliyun.demo.recommendation.model.ProductCandidate;
import com.aliyun.demo.recommendation.model.UserContext;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "recommendation.agentscope", name = "enabled", havingValue = "false",
        matchIfMissing = true)
public class NoopAgentScopeClient implements AgentScopeClient {

    @Override
    public AgentScopeSignals enrich(UserContext userContext, List<ProductCandidate> candidates) {
        return AgentScopeSignals.disabled();
    }
}
