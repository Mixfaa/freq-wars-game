package com.mixfa.freq_wars.api.enumeration;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;

import java.util.Map;

@RequiredArgsConstructor
@Getter
@Accessors(fluent = true)
public enum ResourceConversion {
    MAKE_RADAR_PULSE(
            Map.of(ResourceType.EXECUTABLE_CODE, 10L, ResourceType.METADATA, 5L),
            Map.of(ResourceType.RADAR_PULSE, 1L),
            60,
            ProcessingModule.BASIC_SYNTHESIS_MODULE,
            "Produce one radar pulse to power a radar for two seconds."
    ),
    MAKE_NOISE_BURST(
            Map.of(ResourceType.METADATA, 5L),
            Map.of(ResourceType.NOISE_BURST, 1L),
            60,
            ProcessingModule.BASIC_SYNTHESIS_MODULE,
            "Produce one noise burst to power a jammer for two seconds."
    ),
    MAKE_REPAIR_PATCH(
            Map.of(ResourceType.EXECUTABLE_CODE, 5L),
            Map.of(ResourceType.REPAIR_PATCH, 1L),
            60,
            ProcessingModule.BASIC_SYNTHESIS_MODULE,
            "Produce one repair patch to power a healer for two seconds."
    ),
    MAKE_NOISE_CAPSULE(
            Map.of(ResourceType.METADATA, 2L),
            Map.of(ResourceType.NOISE_CAPSULE, 1L),
            60,
            ProcessingModule.BASIC_SYNTHESIS_MODULE,
            "Produce one noise capsule to power a portable jammer for two seconds."
    ),
    PARSE_RAW_TRAFFIC(
            Map.of(ResourceType.RAW_TRAFFIC, 10L),
            Map.of(ResourceType.METADATA, 2L, ResourceType.HARDWARE_SCRAP, 8L),
            60, // 1 сек
            ProcessingModule.BASIC_SYNTHESIS_MODULE,
            "Separate packet traffic into metadata for synthesis and scrap for construction."
    ),
    DECOMPILE_EXECUTABLE(
            Map.of(ResourceType.EXECUTABLE_CODE, 1L),
            Map.of(ResourceType.METADATA, 5L, ResourceType.HARDWARE_SCRAP, 1L),
            90, // 1.5 сек
            ProcessingModule.BASIC_SYNTHESIS_MODULE,
            "Dismantle executable code to recover metadata and a small amount of scrap."
    ),

    ANALYZE_METADATA(
            Map.of(ResourceType.METADATA, 20L),
            Map.of(ResourceType.EXECUTABLE_CODE, 1L, ResourceType.HARDWARE_SCRAP, 5L),
            180, // 3 сек
            ProcessingModule.ADVANCED_LOGIC_MODULE,
            "Reconstruct executable code from accumulated metadata and recover scrap."
    ),
    COMPILE_SCRIPT(
            Map.of(ResourceType.METADATA, 5L, ResourceType.EXECUTABLE_CODE, 1L),
            Map.of(ResourceType.COMPILED_SCRIPT, 1L),
            240, // 4 сек
            ProcessingModule.ADVANCED_LOGIC_MODULE,
            "Combine metadata and executable code into a script for hash production or malware replication."
    ),
    MINE_CRYPTO(
            Map.of(ResourceType.RAW_TRAFFIC, 40L, ResourceType.COMPILED_SCRIPT, 1L),
            Map.of(ResourceType.CRYPTO_HASH, 2L, ResourceType.HARDWARE_SCRAP, 15L),
            360, // 6 сек
            ProcessingModule.ADVANCED_LOGIC_MODULE,
            "Run a compiled script over raw traffic to produce hashes and recover scrap."
    ),
    FORGE_MALWARE(
            Map.of(ResourceType.RAW_TRAFFIC, 15L, ResourceType.CRYPTO_HASH, 1L),
            Map.of(ResourceType.MALWARE, 1L),
            300, // 5 сек
            ProcessingModule.ADVANCED_LOGIC_MODULE,
            "Combine hashes and raw traffic into a malware payload for extracting identities."
    ),

    EXTRACT_IDENTITIES(
            Map.of(ResourceType.MALWARE, 1L, ResourceType.RAW_TRAFFIC, 50L),
            Map.of(ResourceType.SEALED_IDENTITIES, 1L, ResourceType.HARDWARE_SCRAP, 20L),
            600, // 10 сек
            ProcessingModule.ADVANCED_LOGIC_MODULE,
            "Use a malware payload to extract sealed identities and scrap from traffic."
    ),
    OPTIMIZE_MALWARE(
            Map.of(ResourceType.MALWARE, 1L, ResourceType.COMPILED_SCRIPT, 2L),
            Map.of(ResourceType.MALWARE, 3L),
            420, // 7 сек
            ProcessingModule.ADVANCED_LOGIC_MODULE,
            "Consume compiled scripts to replicate an existing malware payload."
    ),
    DECRYPT_IDENTITY(
            Map.of(ResourceType.SEALED_IDENTITIES, 1L, ResourceType.CRYPTO_HASH, 3L),
            Map.of(ResourceType.DECRYPTED_MINDS, 1L, ResourceType.HARDWARE_SCRAP, 10L),
            1200, // 20 сек
            ProcessingModule.QUANTUM_DECRYPTOR_MODULE,
            "Process a sealed identity with hashes to recover a decrypted mind and salvage scrap."
    ),
    PRESS_PLATES(
            Map.of(ResourceType.HARDWARE_SCRAP, 6L),
            Map.of(ResourceType.PLATE, 3L),
            60, ProcessingModule.BASIC_SYNTHESIS_MODULE,
            "Press scrap into structural plates."
    ),
    DRAW_WIRE(
            Map.of(ResourceType.HARDWARE_SCRAP, 4L),
            Map.of(ResourceType.WIRE, 8L),
            60, ProcessingModule.BASIC_SYNTHESIS_MODULE,
            "Draw conductive wire from salvaged metal."
    ),
    WIND_COIL(
            Map.of(ResourceType.WIRE, 6L, ResourceType.PLATE, 1L),
            Map.of(ResourceType.COIL, 2L),
            90, ProcessingModule.BASIC_SYNTHESIS_MODULE,
            "Wind wire around a metal core."
    ),
    ETCH_BOARD(
            Map.of(ResourceType.WIRE, 4L, ResourceType.PLATE, 1L, ResourceType.METADATA, 2L),
            Map.of(ResourceType.CIRCUIT_BOARD, 2L),
            120, ProcessingModule.BASIC_SYNTHESIS_MODULE,
            "Use metadata as the pattern for circuit traces."
    ),
    BUILD_CAPACITOR(
            Map.of(ResourceType.PLATE, 2L, ResourceType.COIL, 1L, ResourceType.CIRCUIT_BOARD, 1L),
            Map.of(ResourceType.CAPACITOR, 2L),
            120, ProcessingModule.BASIC_SYNTHESIS_MODULE,
            "Assemble insulated storage cells."
    ),
    FABRICATE_CHIP(
            Map.of(ResourceType.CIRCUIT_BOARD, 2L, ResourceType.EXECUTABLE_CODE, 4L, ResourceType.COMPILED_SCRIPT, 1L),
            Map.of(ResourceType.LOGIC_CHIP, 2L),
            180, ProcessingModule.ADVANCED_LOGIC_MODULE,
            "Program a pair of logic chips."
    ),
    STABILIZE_CORE(
            Map.of(ResourceType.LOGIC_CHIP, 2L, ResourceType.CAPACITOR, 2L, ResourceType.COIL, 2L, ResourceType.CRYPTO_HASH, 6L),
            Map.of(ResourceType.QUANTUM_CORE, 1L),
            300, ProcessingModule.QUANTUM_DECRYPTOR_MODULE,
            "Stabilize a quantum processor with paired coils."
    ),
    DRAW_WIRE_BATCH(
            Map.of(ResourceType.HARDWARE_SCRAP, 12L, ResourceType.EXECUTABLE_CODE, 1L),
            Map.of(ResourceType.WIRE, 32L),
            90, ProcessingModule.ADVANCED_LOGIC_MODULE,
            "Spend executable code to draw more wire per unit of scrap."
    ),
    ASSEMBLE_BOARDS(
            Map.of(ResourceType.WIRE, 8L, ResourceType.PLATE, 2L, ResourceType.METADATA, 4L, ResourceType.COMPILED_SCRIPT, 1L),
            Map.of(ResourceType.CIRCUIT_BOARD, 8L),
            150, ProcessingModule.ADVANCED_LOGIC_MODULE,
            "Use a compiled template to double board yield."
    );

    private final Map<ResourceType, Long> input;
    private final Map<ResourceType, Long> output;
    private final int tickDuration;
    private final ProcessingModule requiredModule;
    private final String description;
}
