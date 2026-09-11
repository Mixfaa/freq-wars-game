package com.mixfa.freq_wars.api.enumeration;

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
    JAMMER(ResourceType.HARDWARE_SCRAP.makeCost(50)),
    RADAR(ResourceType.HARDWARE_SCRAP.makeCost(200)),
    STRUCTURE_UPDATE(Map.of(
            ResourceType.EXECUTABLE_CODE, 50L,
            ResourceType.HARDWARE_SCRAP, 100L
    )),
    INSTALL_MODULE(Map.of(
            ResourceType.HARDWARE_SCRAP, 200L,
            ResourceType.COMPILED_SCRIPT, 50L,
            ResourceType.EXECUTABLE_CODE, 50L
    )),
    TRANSMITTER(Map.of(ResourceType.HARDWARE_SCRAP, 50L)),
    PORTABLE_JAMMER(Map.of(
            ResourceType.HARDWARE_SCRAP, 25L
    ));

    @Getter
    private final Map<ResourceType, Long> costs;
}