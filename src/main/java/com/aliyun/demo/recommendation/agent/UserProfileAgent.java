package com.aliyun.demo.recommendation.agent;

import java.util.Map;

import com.aliyun.demo.recommendation.model.AgentRole;
import com.aliyun.demo.recommendation.model.AgentRunResult;
import com.aliyun.demo.recommendation.model.UserContext;
import com.aliyun.demo.recommendation.service.ProfileService;
import com.aliyun.demo.recommendation.service.RecommendationSession;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(10)
public class UserProfileAgent implements RecommendationAgent {

    private final ProfileService profileService;

    public UserProfileAgent(ProfileService profileService) {
        this.profileService = profileService;
    }

    @Override
    public String name() {
        return "user-profile-agent";
    }

    @Override
    public AgentRole role() {
        return AgentRole.PROFILE;
    }

    @Override
    public String responsibility() {
        return "Builds a unified user profile from request signals and known user segments.";
    }

    @Override
    public AgentRunResult run(RecommendationSession session) {
        UserContext context = profileService.buildContext(session.request());
        session.userContext(context);
        session.putSignal("segment", context.segment());
        session.putSignal("coldStart", context.coldStart());

        return AgentRunResult.of("Profile built for segment " + context.segment(),
                Map.of(
                        "recentCategoryCount", context.recentCategories().size(),
                        "interestCount", context.interests().size(),
                        "maxPrice", context.maxPrice()
                ),
                context.recentCategories());
    }
}
