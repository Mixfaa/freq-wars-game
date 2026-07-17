package com.mixfa.freq_wars.api.model;

import java.util.Map;

public enum ResourceType {
    // can be obtained via excavation
    HARDWARE_SCRAP, //used only to create structures

    RAW_TRAFFIC,
    EXECUTABLE_CODE,
    CRYPTO_HASH,
    SEALED_IDENTITIES,

    // can be created from basic resources
    TRASH_DATA,
    METADATA,
    COMPILED_SCRIPT,
    MALWARE,
    DECRYPTED_MINDS;

    public Map<ResourceType, Long> makeCost(long cost) {
        return Map.of(this, cost);
    }
}
