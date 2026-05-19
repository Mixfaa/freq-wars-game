package com.mixfa.freq_wars.internal.logic.model;

import com.mixfa.freq_wars.api.model.ResourceType;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Map;

@RequiredArgsConstructor
public enum Costs {
    MINER(ResourceType.CLOUD_TOKEN.makeCost(10)),
    PROCESSOR(ResourceType.CLOUD_TOKEN.makeCost(20));

    @Getter
    private final Map<ResourceType, Long> costs;
}
