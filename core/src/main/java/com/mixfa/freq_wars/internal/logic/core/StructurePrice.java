package com.mixfa.freq_wars.internal.logic.core;

import com.mixfa.freq_wars.api.model.ResourceType;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Map;

@RequiredArgsConstructor
public enum StructurePrice {
    MINER(ResourceType.HARDWARE_SCRAP.makeCost(10)),
    PROCESSOR(ResourceType.HARDWARE_SCRAP.makeCost(20)),
    MINER_UPGRADE(ResourceType.HARDWARE_SCRAP.makeCost(50)),
    PROCESSOR_UPGRADE(ResourceType.HARDWARE_SCRAP.makeCost(100)),
    STRUCTURE(ResourceType.HARDWARE_SCRAP.makeCost(20)),
    HEALER(ResourceType.HARDWARE_SCRAP.makeCost(30)),
    JAMMER(ResourceType.HARDWARE_SCRAP.makeCost(50));

    @Getter
    private final Map<ResourceType, Long> costs;
}