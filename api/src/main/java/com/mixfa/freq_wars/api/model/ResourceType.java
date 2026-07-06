package com.mixfa.freq_wars.api.model;

import java.util.Map;

public enum ResourceType {
    ORE_ALPHA,
    ORE_BETA,
    ORE_GAMMA,
    CLOUD_TOKEN;

    public static ResourceType fromOreType(WorldMapComponentType type) {
        return switch (type) {
            case ORE_ALPHA -> ORE_ALPHA;
            case ORE_BETA -> ORE_BETA;
            case ORE_GAMMA -> ORE_GAMMA;
            default -> null;
        };
    }

    public Map<ResourceType, Long> makeCost(long cost) {
        return Map.of(this, cost);
    }
}
