package com.mixfa.freq_wars.api.model;

import java.util.Map;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;

@RequiredArgsConstructor
@Getter
@Accessors(fluent = true)
public enum ResourceConvertion {
        PARSE_RAW_TRAFFIC(
                        Map.of(ResourceType.RAW_TRAFFIC, 10L),
                        Map.of(ResourceType.METADATA, 2L, ResourceType.TRASH_DATA, 8L),
                        SimpleDuration.ofTicks(20)),
        FLUSH_TRASH(
                        Map.of(ResourceType.TRASH_DATA, 10L),
                        Map.of(), // Пустой вывод — данные просто удаляются
                        SimpleDuration.ofTicks(10)),
        COMPILE_SCRIPT(
                        Map.of(ResourceType.METADATA, 5L, ResourceType.EXECUTABLE_CODE, 1L),
                        Map.of(ResourceType.COMPILED_SCRIPT, 1L),
                        SimpleDuration.ofTicks(50)),
        FORGE_MALWARE(
                        Map.of(ResourceType.RAW_TRAFFIC, 15L, ResourceType.CRYPTO_HASH, 1L),
                        Map.of(ResourceType.MALWARE, 1L),
                        SimpleDuration.ofTicks(80)),
        DECRYPT_IDENTITY(
                        Map.of(ResourceType.SEALED_IDENTITIES, 1L, ResourceType.CRYPTO_HASH, 3L),
                        Map.of(ResourceType.DECRYPTED_MINDS, 1L),
                        SimpleDuration.ofTicks(200)),

        DECOMPILE_EXECUTABLE(
                        Map.of(ResourceType.EXECUTABLE_CODE, 1L),
                        Map.of(ResourceType.METADATA, 5L),
                        SimpleDuration.ofTicks(30));

        private final Map<ResourceType, Long> input;
        private final Map<ResourceType, Long> output;
        private final SimpleDuration simpleDuration;
}
