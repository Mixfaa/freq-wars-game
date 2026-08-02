package com.mixfa.freq_wars.api.model;

import java.util.Map;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;

@RequiredArgsConstructor
@Getter
@Accessors(fluent = true)
public enum ResourceConvertion {

        // ==========================================
        // БАЗОВЫЕ ОПЕРАЦИИ (0.5 - 1.5 секунды)
        // ==========================================

        FLUSH_TRASH(
                Map.of(ResourceType.HARDWARE_SCRAP, 20L),
                Map.of(), // Пустой вывод
                30 // 0.5 сек
        ),
        PARSE_RAW_TRAFFIC(
                Map.of(ResourceType.RAW_TRAFFIC, 10L),
                Map.of(ResourceType.METADATA, 2L, ResourceType.HARDWARE_SCRAP, 8L),
                60 // 1 сек (основной процесс добычи базовых ресурсов)
        ),
        DECOMPILE_EXECUTABLE(
                Map.of(ResourceType.EXECUTABLE_CODE, 1L),
                Map.of(ResourceType.METADATA, 5L, ResourceType.HARDWARE_SCRAP, 1L),
                90 // 1.5 сек (переработка кода на запчасти)
        ),

        // ==========================================
        // ПРОМЕЖУТОЧНАЯ ЛОГИКА (3 - 6 секунд)
        // ==========================================

        ANALYZE_METADATA(
                // Ищем полезный код в горе логов
                Map.of(ResourceType.METADATA, 20L),
                Map.of(ResourceType.EXECUTABLE_CODE, 1L, ResourceType.HARDWARE_SCRAP, 5L),
                180 // 3 сек
        ),
        COMPILE_SCRIPT(
                Map.of(ResourceType.METADATA, 5L, ResourceType.EXECUTABLE_CODE, 1L),
                Map.of(ResourceType.COMPILED_SCRIPT, 1L),
                240 // 4 сек
        ),
        MINE_CRYPTO(
                // Использование сырого трафика и скриптов для майнинга хэшей
                Map.of(ResourceType.RAW_TRAFFIC, 40L, ResourceType.COMPILED_SCRIPT, 1L),
                Map.of(ResourceType.CRYPTO_HASH, 2L, ResourceType.HARDWARE_SCRAP, 15L),
                360 // 6 сек
        ),
        FORGE_MALWARE(
                Map.of(ResourceType.RAW_TRAFFIC, 15L, ResourceType.CRYPTO_HASH, 1L),
                Map.of(ResourceType.MALWARE, 1L),
                300 // 5 сек
        ),

        // ==========================================
        // СЛОЖНЫЕ ВЫЧИСЛЕНИЯ (10 - 20 секунд)
        // ==========================================

        EXTRACT_IDENTITIES(
                // Запуск малвари в поток трафика для кражи личностей
                Map.of(ResourceType.MALWARE, 1L, ResourceType.RAW_TRAFFIC, 50L),
                Map.of(ResourceType.SEALED_IDENTITIES, 1L, ResourceType.HARDWARE_SCRAP, 20L),
                600 // 10 сек
        ),
        OPTIMIZE_MALWARE(
                // Улучшение вируса: тратим 1 малварь и 2 скрипта, получаем 3 малвари
                Map.of(ResourceType.MALWARE, 1L, ResourceType.COMPILED_SCRIPT, 2L),
                Map.of(ResourceType.MALWARE, 3L),
                420 // 7 сек (выгодно, но требует отдельного конвейера скриптов)
        ),
        DECRYPT_IDENTITY(
                // Эндгейм конверсия: вскрытие украденных личностей крипто-хэшами
                Map.of(ResourceType.SEALED_IDENTITIES, 1L, ResourceType.CRYPTO_HASH, 3L),
                Map.of(ResourceType.DECRYPTED_MINDS, 1L, ResourceType.HARDWARE_SCRAP, 10L),
                1200 // 20 сек (самая тяжелая операция)
        );

        private final Map<ResourceType, Long> input;
        private final Map<ResourceType, Long> output;
        private final int tickDuration;
}