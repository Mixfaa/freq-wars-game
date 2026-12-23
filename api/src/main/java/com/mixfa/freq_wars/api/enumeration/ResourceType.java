package com.mixfa.freq_wars.api.enumeration;

import java.util.Map;

public enum ResourceType {
    HARDWARE_SCRAP("Salvaged hardware pays for construction and upgrades. Mine scrap deposits or collect it as a processor byproduct."),
    RAW_TRAFFIC("Packet traffic from a drill. Parse it for metadata and scrap, or feed it into advanced recipes."),
    EXECUTABLE_CODE("Program fragments for radar pulses and repair patches. Mine them directly or assemble them from metadata."),
    CRYPTO_HASH("Hashes recovered from deposits or produced with compiled scripts. Processors use them to forge malware and decrypt identities."),
    SEALED_IDENTITIES("Locked identity records recovered from deposits or extracted from traffic. Combine them with crypto hashes to recover decrypted minds."),
    RADAR_PULSE("Powers a radar for two seconds.", true),
    NOISE_BURST("Powers a jammer for two seconds.", true),
    REPAIR_PATCH("Powers a healer for two seconds.", true),
    NOISE_CAPSULE("Powers a portable jammer for two seconds.", true),
    METADATA("Data extracted from traffic or executable code. Use it to produce radar pulses and jammer supplies or use it to compile scripts."),
    COMPILED_SCRIPT("A program assembled from executable code and metadata. It is consumed when producing hashes or multiplying malware."),
    MALWARE("A payload forged from traffic and hashes. Use it to extract sealed identities or replicate it with compiled scripts."),
    DECRYPTED_MINDS("Recovered identity data from the quantum decryptor. Deliver it to the core for Project Ascension."),
    PLATE("Pressed scrap for coils, capacitor housings and power infrastructure."),
    WIRE("Conductive strands for circuits, coils and solar arrays."),
    COIL("A wound electromagnet for batteries, fusion reactors and quantum cores."),
    CIRCUIT_BOARD("A wired board etched with metadata. Used in logic chips and grid equipment."),
    CAPACITOR("Charge storage for battery banks, quantum cores and fusion research."),
    LOGIC_CHIP("Programmable silicon for industrial automation and quantum computing."),
    QUANTUM_CORE("A stabilized quantum processor for fusion and Project Ascension.");

    private final String description;

    private final boolean consumable;

    ResourceType(String description) {
        this(description, false);
    }

    ResourceType(String description, boolean consumable) {
        this.consumable = consumable;
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public boolean isConsumable() {
        return consumable;
    }

    public static final ResourceType[] VALUES = values();

    public Map<ResourceType, Long> makeCost(long cost) {
        return Map.of(this, cost);
    }
}
