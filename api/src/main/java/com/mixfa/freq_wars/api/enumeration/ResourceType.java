package com.mixfa.freq_wars.api.enumeration;

import java.util.Arrays;
import java.util.Map;

public enum ResourceType {
    // can be obtained via excavation
    HARDWARE_SCRAP, //used only to create structures

    // Базовые чистые ресурсы (добываются майнером)
    RAW_TRAFFIC,
    EXECUTABLE_CODE,
    CRYPTO_HASH,
    SEALED_IDENTITIES,

    // Зараженные ресурсы (добываются майнером на зараженных жилах)
    INFECTED_RAW_TRAFFIC,
    INFECTED_EXECUTABLE_CODE,
    INFECTED_CRYPTO_HASH,
    INFECTED_SEALED_IDENTITIES,

    // Промежуточные и высокоуровневые ресурсы
    METADATA,
    COMPILED_SCRIPT,
    MALWARE,
    DECRYPTED_MINDS;

    public static final ResourceType[] forTasks = Arrays.stream(ResourceType.values())
            .filter(type -> !type.name().startsWith("INFECTED"))
            .toArray(ResourceType[]::new);

    public ResourceType infected() {
        return switch (this) {
            case RAW_TRAFFIC -> INFECTED_RAW_TRAFFIC;
            case EXECUTABLE_CODE -> INFECTED_EXECUTABLE_CODE;
            case CRYPTO_HASH -> INFECTED_CRYPTO_HASH;
            case SEALED_IDENTITIES -> INFECTED_SEALED_IDENTITIES;
            default -> this;
        };
    }

    public ResourceType uninfected() {
        return switch (this) {
            case INFECTED_CRYPTO_HASH -> CRYPTO_HASH;
            case INFECTED_SEALED_IDENTITIES -> SEALED_IDENTITIES;
            case INFECTED_EXECUTABLE_CODE ->  EXECUTABLE_CODE;
            case INFECTED_RAW_TRAFFIC ->  RAW_TRAFFIC;
            default -> this;
        };
    }

    public static final ResourceType[] VALUES = values();

    public Map<ResourceType, Long> makeCost(long cost) {
        return Map.of(this, cost);
    }
}