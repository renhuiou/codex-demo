package com.aliyun.demo.recommendation.agent;

import java.util.Map;

import com.aliyun.demo.recommendation.agentscope.AgentScopeClient;
import com.aliyun.demo.recommendation.agentscope.AgentScopeSignals;
import com.aliyun.demo.recommendation.model.AgentRole;
import com.aliyun.demo.recommendation.model.AgentRunResult;
import com.aliyun.demo.recommendation.service.RecommendationSession;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(30)
public class AgentScopeSignalAgent implements RecommendationAgent {

    private final AgentScopeClient agentScopeClient;

    public AgentScopeSignalAgent(AgentScopeClient agentScopeClient) {
        this.agentScopeClient = agentScopeClient;
    }

    @Override
    public String name() {
        return "agentscope-signal-agent";
    }

    @Override
    public AgentRole role() {
        return AgentRole.AGENTSCOPE_SIGNAL;
    }

    @Override
    public String responsibility() {
        return "Optionally asks an AgentScope sidecar for collaborative signal enrichment.";
    }

    @Override
    public AgentRunResult run(RecommendationSession session) {
        AgentScopeSignals signals = agentScopeClient.enrich(session.userContext(), session.candidates());
        session.putSignal("agentscopeAffinity", signals.affinity());
        session.putSignal("explorationBoost", signals.explorationBoost());
        session.putSignal("agentscopeSignals", signals.signals());

        return AgentRunResult.of("AgentScope affinity: " + signals.affinity(),
                Map.of("explorationBoost", signals.explorationBoost(), "affinity", signals.affinity()),
                session.candidates().stream().map(candidate -> candidate.product().id()).toList());
    }
}
