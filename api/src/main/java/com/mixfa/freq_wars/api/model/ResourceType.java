package com.mixfa.freq_wars.api.model;

import java.util.Map;

public enum ResourceType {
    // can be obtained via excavation
    HARDWARE_SCRAP, //used only to create structures

    RAW_TRAFFIC,
    EXECUTABLE_CODE,
    CRYPTO_HASH,
    SEALED_IDENTITIES,


    METADATA,
    COMPILED_SCRIPT,
    MALWARE,
    DECRYPTED_MINDS;

    public static final ResourceType[] VALUES = values();

    public Map<ResourceType, Long> makeCost(long cost) {
        return Map.of(this, cost);
    }
}
