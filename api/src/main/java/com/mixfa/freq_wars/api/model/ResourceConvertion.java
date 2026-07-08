package com.mixfa.freq_wars.api.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;

import java.util.Map;

@RequiredArgsConstructor
@Getter
@Accessors(fluent = true)
public enum ResourceConvertion {
    ALPHA_TO_BETA(
            Map.of(ResourceType.ORE_ALPHA, 100L),
            Map.of(ResourceType.ORE_BETA, 80L),
            SimpleDuration.defaultDuration()
    ),


    BETA_TO_GAMMA(
            Map.of(ResourceType.ORE_BETA, 100L),
            Map.of(ResourceType.ORE_GAMMA, 70L),
            SimpleDuration.defaultDuration()
    ),

    GAMMA_TO_CLOUD_TOKEN(
            Map.of(ResourceType.ORE_GAMMA, 100L),
            Map.of(ResourceType.CLOUD_TOKEN, 50L),
            SimpleDuration.defaultDuration()
    ),

    CLOUD_TOKEN_TO_ALPHA(
            Map.of(ResourceType.CLOUD_TOKEN, 10L),
            Map.of(ResourceType.ORE_ALPHA, 500L),
            SimpleDuration.defaultDuration()
    ),

    CLOUD_TOKEN_TO_BETA(
            Map.of(ResourceType.CLOUD_TOKEN, 10L),
            Map.of(ResourceType.ORE_BETA, 200L),
            SimpleDuration.defaultDuration()
    ),

    CLOUD_TOKEN_TO_GAMMA(
            Map.of(ResourceType.CLOUD_TOKEN, 10L),
            Map.of(ResourceType.ORE_GAMMA, 15L),
            SimpleDuration.defaultDuration()
    );

    private final Map<ResourceType, Long> input;
    private final Map<ResourceType, Long> output;
    private final SimpleDuration simpleDuration;
}
