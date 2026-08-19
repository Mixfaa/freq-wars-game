package com.mixfa.freq_wars.api.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;

import java.util.Map;

@RequiredArgsConstructor
@Getter
@Accessors(fluent = true)
public enum ResourceConvertion {
        /* Ресурсы которые можно добыть через miner
        ResourceType.SEALED_IDENTITIES
        ResourceType.CRYPTO_HASH
        ResourceType.EXECUTABLE_CODE
        ResourceType.RAW_TRAFFIC
        ResourceType.HARDWARE_SCRAP
         */
    // ==========================================
    // БАЗОВЫЕ ОПЕРАЦИИ (0.5 - 1.5 секунды)
    // ==========================================

    PURIFY_TRAFFIC(
            Map.of(ResourceType.INFECTED_RAW_TRAFFIC, 50L),
            Map.of(ResourceType.RAW_TRAFFIC, 50L),
            60, // 1 сек
            ProcessingModule.PURIFICATION_MODULE
    ),
    PURIFY_EXECUTABLE(
            Map.of(ResourceType.INFECTED_EXECUTABLE_CODE, 20L),
            Map.of(ResourceType.EXECUTABLE_CODE, 20L),
            90, // 1.5 сек
            ProcessingModule.PURIFICATION_MODULE
    ),
    PURIFY_CRYPTO(
            Map.of(ResourceType.INFECTED_CRYPTO_HASH, 10L),
            Map.of(ResourceType.CRYPTO_HASH, 10L),
            180, // 3 сек
            ProcessingModule.PURIFICATION_MODULE
    ),
    PURIFY_IDENTITIES(
            Map.of(ResourceType.INFECTED_SEALED_IDENTITIES, 5L),
            Map.of(ResourceType.SEALED_IDENTITIES, 5L),
            180, // 3 сек
            ProcessingModule.PURIFICATION_MODULE
    ),

    FLUSH_TRASH(
            Map.of(ResourceType.HARDWARE_SCRAP, 20L),
            Map.of(), // Пустой вывод
            30, // 0.5 сек
            ProcessingModule.BASIC_SYNTHESIS_MODULE
    ),
    PARSE_RAW_TRAFFIC(
            Map.of(ResourceType.RAW_TRAFFIC, 10L),
            Map.of(ResourceType.METADATA, 2L, ResourceType.HARDWARE_SCRAP, 8L),
            60, // 1 сек
            ProcessingModule.BASIC_SYNTHESIS_MODULE
    ),
    DECOMPILE_EXECUTABLE(
            Map.of(ResourceType.EXECUTABLE_CODE, 1L),
            Map.of(ResourceType.METADATA, 5L, ResourceType.HARDWARE_SCRAP, 1L),
            90, // 1.5 сек
            ProcessingModule.BASIC_SYNTHESIS_MODULE
    ),

    // ==========================================
    // ПРОМЕЖУТОЧНАЯ ЛОГИКА (3 - 6 секунд)
    // ==========================================

    ANALYZE_METADATA(
            Map.of(ResourceType.METADATA, 20L),
            Map.of(ResourceType.EXECUTABLE_CODE, 1L, ResourceType.HARDWARE_SCRAP, 5L),
            180, // 3 сек
            ProcessingModule.ADVANCED_LOGIC_MODULE
    ),
    COMPILE_SCRIPT(
            Map.of(ResourceType.METADATA, 5L, ResourceType.EXECUTABLE_CODE, 1L),
            Map.of(ResourceType.COMPILED_SCRIPT, 1L),
            240, // 4 сек
            ProcessingModule.ADVANCED_LOGIC_MODULE
    ),
    MINE_CRYPTO(
            Map.of(ResourceType.RAW_TRAFFIC, 40L, ResourceType.COMPILED_SCRIPT, 1L),
            Map.of(ResourceType.CRYPTO_HASH, 2L, ResourceType.HARDWARE_SCRAP, 15L),
            360, // 6 сек
            ProcessingModule.ADVANCED_LOGIC_MODULE
    ),
    FORGE_MALWARE(
            Map.of(ResourceType.RAW_TRAFFIC, 15L, ResourceType.CRYPTO_HASH, 1L),
            Map.of(ResourceType.MALWARE, 1L),
            300, // 5 сек
            ProcessingModule.ADVANCED_LOGIC_MODULE
    ),

    // ==========================================
    // СЛОЖНЫЕ ВЫЧИСЛЕНИЯ И ЭНДГЕЙМ (7 - 20 секунд)
    // ==========================================

    EXTRACT_IDENTITIES(
            Map.of(ResourceType.MALWARE, 1L, ResourceType.RAW_TRAFFIC, 50L),
            Map.of(ResourceType.SEALED_IDENTITIES, 1L, ResourceType.HARDWARE_SCRAP, 20L),
            600, // 10 сек
            ProcessingModule.ADVANCED_LOGIC_MODULE
    ),
    OPTIMIZE_MALWARE(
            Map.of(ResourceType.MALWARE, 1L, ResourceType.COMPILED_SCRIPT, 2L),
            Map.of(ResourceType.MALWARE, 3L),
            420, // 7 сек
            ProcessingModule.ADVANCED_LOGIC_MODULE
    ),
    DECRYPT_IDENTITY(
            Map.of(ResourceType.SEALED_IDENTITIES, 1L, ResourceType.CRYPTO_HASH, 3L),
            Map.of(ResourceType.DECRYPTED_MINDS, 1L, ResourceType.HARDWARE_SCRAP, 10L),
            1200, // 20 сек
            ProcessingModule.QUANTUM_DECRYPTOR_MODULE
    );

    private final Map<ResourceType, Long> input;
    private final Map<ResourceType, Long> output;
    private final int tickDuration;
    private final ProcessingModule requiredModule;
}