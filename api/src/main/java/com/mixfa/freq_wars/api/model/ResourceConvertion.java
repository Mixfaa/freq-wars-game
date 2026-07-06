package com.mixfa.freq_wars.api.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;

import java.util.Map;

@RequiredArgsConstructor
@Getter
@Accessors(fluent = true)
public enum ResourceConvertion {
    CONVERTION_ONE(
            Map.of(),
            Map.of(),
            1.0f
    );

    private final Map<ResourceType, Long> input;
    private final Map<ResourceType, Long> output;
    private final float time;
}
