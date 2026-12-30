package com.mixfa.freq_wars.api.enumeration;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Map;

@RequiredArgsConstructor
public enum StructurePrice {
    MINER(ResourceType.HARDWARE_SCRAP.makeCost(10)),
    BIG_MINER_2X2(ResourceType.HARDWARE_SCRAP.makeCost(35)),
    BIG_MINER_3X3(ResourceType.HARDWARE_SCRAP.makeCost(75)),
    PROCESSOR(ResourceType.HARDWARE_SCRAP.makeCost(20)),
    MINER_UPGRADE(Map.of(ResourceType.HARDWARE_SCRAP, 50L, ResourceType.COIL, 4L)),
    PROCESSOR_UPGRADE(Map.of(ResourceType.HARDWARE_SCRAP, 100L, ResourceType.CIRCUIT_BOARD, 8L)),
    STRUCTURE(ResourceType.HARDWARE_SCRAP.makeCost(20)),
    HEALER(ResourceType.HARDWARE_SCRAP.makeCost(30)),
    JAMMER(ResourceType.HARDWARE_SCRAP.makeCost(50)),
    RADAR(ResourceType.HARDWARE_SCRAP.makeCost(200)),
    STRUCTURE_UPDATE(Map.of(
            ResourceType.EXECUTABLE_CODE, 50L,
            ResourceType.HARDWARE_SCRAP, 100L,
            ResourceType.WIRE, 12L
    )),
    INSTALL_MODULE(Map.of(
            ResourceType.HARDWARE_SCRAP, 200L,
            ResourceType.CIRCUIT_BOARD, 10L,
            ResourceType.EXECUTABLE_CODE, 50L
    )),
    SOLAR_ARRAY(Map.of(ResourceType.PLATE, 12L, ResourceType.WIRE, 24L)),
    BATTERY(Map.of(ResourceType.PLATE, 10L, ResourceType.CAPACITOR, 12L, ResourceType.COIL, 6L)),
    FUSION_REACTOR(Map.of(ResourceType.QUANTUM_CORE, 12L, ResourceType.COIL, 30L, ResourceType.LOGIC_CHIP, 20L)),
    OUTPOST(ResourceType.HARDWARE_SCRAP.makeCost(250)),
    TRANSMITTER(Map.of(ResourceType.HARDWARE_SCRAP, 50L)),
    PORTABLE_JAMMER(Map.of(
            ResourceType.HARDWARE_SCRAP, 25L
    ));

    @Getter
    private final Map<ResourceType, Long> costs;
}