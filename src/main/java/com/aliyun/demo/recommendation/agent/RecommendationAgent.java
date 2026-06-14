package com.aliyun.demo.recommendation.agent;

import com.aliyun.demo.recommendation.model.AgentRole;
import com.aliyun.demo.recommendation.model.AgentRunResult;
import com.aliyun.demo.recommendation.service.RecommendationSession;

public interface RecommendationAgent {

    String name();

    AgentRole role();

    String responsibility();

    AgentRunResult run(RecommendationSession session);
}
