package com.aliyun.demo.recommendation.agentscope;

import java.util.List;

import com.aliyun.demo.recommendation.model.ProductCandidate;
import com.aliyun.demo.recommendation.model.UserContext;

public interface AgentScopeClient {

    AgentScopeSignals enrich(UserContext userContext, List<ProductCandidate> candidates);
}
