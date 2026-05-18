package com.mixfa.freq_wars.api.model;

import java.util.Map;

public enum ResourceType {
    ORE_ALPHA,
    ORE_BETA,
    ORE_GAMMA,
    CLOUD_TOKEN;

    public Map<ResourceType, Long> makeCost(long cost) {
        return Map.of(this, cost);
    }
}
