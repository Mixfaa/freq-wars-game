package com.mixfa.freq_wars.internal.logic.core;

import com.mixfa.freq_wars.api.model.ResourceType;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Map;

@RequiredArgsConstructor
public enum StructurePrice {
    MINER(ResourceType.HARDWARE_SCRAP.makeCost(10)),
    PROCESSOR(ResourceType.HARDWARE_SCRAP.makeCost(20)),
    BANDWIDTH_PIPE(ResourceType.HARDWARE_SCRAP.makeCost(100)),
    MINER_UPGRADE(ResourceType.HARDWARE_SCRAP.makeCost(50)),
    PROCESSOR_UPGRADE(ResourceType.HARDWARE_SCRAP.makeCost(100)),
    BANDWIDTHPIPE_UPGRADE(ResourceType.HARDWARE_SCRAP.makeCost(200)),
    STRUCTURE(ResourceType.HARDWARE_SCRAP.makeCost(20));

    @Getter
    private final Map<ResourceType, Long> costs;
}
