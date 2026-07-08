package com.mixfa.freq_wars.internal.logic.model;

import com.mixfa.freq_wars.api.model.ResourceType;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Map;

@RequiredArgsConstructor
public enum StructurePrice {
    MINER(ResourceType.CLOUD_TOKEN.makeCost(10)),
    PROCESSOR(ResourceType.CLOUD_TOKEN.makeCost(20)),
    MINER_UPGRADE(ResourceType.CLOUD_TOKEN.makeCost(50)),
    PROCESSOR_UPGRADE(ResourceType.CLOUD_TOKEN.makeCost(100));

    @Getter
    private final Map<ResourceType, Long> costs;
}
