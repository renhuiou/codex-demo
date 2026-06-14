package com.aliyun.demo.recommendation.model;

import java.util.List;

public record AgentTopology(List<Node> nodes) {

    public AgentTopology {
        nodes = nodes == null ? List.of() : List.copyOf(nodes);
    }

    public record Node(int order, String name, AgentRole role, String responsibility) {
    }
}
