package com.mixfa.freq_wars.api.enumeration;

import java.util.List;
import java.util.Map;

import static com.mixfa.freq_wars.api.enumeration.ResourceType.*;

public enum Technology {
    ELECTRONICS("Electronics", "Circuit boards and capacitors", 15,
            Map.of(METADATA, 5L, WIRE, 2L)),
    SOLAR("Solar energy", "Solar arrays", 15,
            Map.of(PLATE, 2L, WIRE, 3L)),
    STORAGE("Energy storage", "Battery banks", 20,
            Map.of(CAPACITOR, 1L, COIL, 1L), SOLAR, ELECTRONICS),
    LOGIC("Advanced logic", "Advanced logic module, scripts, malware and logic chips", 30,
            Map.of(CIRCUIT_BOARD, 1L, EXECUTABLE_CODE, 4L), ELECTRONICS),
    AUTOMATION("Industrial automation", "Automated wire drawing and high-yield board assembly", 25,
            Map.of(LOGIC_CHIP, 1L, COIL, 2L), LOGIC),
    QUANTUM("Quantum computing", "Quantum decryptor, decrypted minds and quantum cores", 45,
            Map.of(LOGIC_CHIP, 1L, CRYPTO_HASH, 5L, COMPILED_SCRIPT, 2L), LOGIC),
    FUSION("Fusion energy", "Continuous 300 kW reactors", 40,
            Map.of(CAPACITOR, 2L, QUANTUM_CORE, 1L), STORAGE, QUANTUM),
    ASCENSION("Collective intelligence", "Project Ascension", 60,
            Map.of(QUANTUM_CORE, 1L, DECRYPTED_MINDS, 2L), AUTOMATION, QUANTUM);

    public final String title, unlocks;
    public final int seconds;
    public final Map<ResourceType, Long> costPerSecond;
    public final List<Technology> prerequisites;

    Technology(String title, String unlocks, int seconds, Map<ResourceType, Long> cost, Technology... prerequisites) {
        this.title = title;
        this.unlocks = unlocks;
        this.seconds = seconds;
        this.costPerSecond = cost;
        this.prerequisites = List.of(prerequisites);
    }

    public static Technology required(ProcessingModule module) {
        return switch (module) {
            case BASIC_SYNTHESIS_MODULE -> null;
            case ADVANCED_LOGIC_MODULE -> LOGIC;
            case QUANTUM_DECRYPTOR_MODULE -> QUANTUM;
        };
    }

    public static Technology required(ResourceConversion recipe) {
        return switch (recipe) {
            case ETCH_BOARD, BUILD_CAPACITOR -> ELECTRONICS;
            case DRAW_WIRE_BATCH, ASSEMBLE_BOARDS -> AUTOMATION;
            default -> required(recipe.requiredModule());
        };
    }

    public static Technology required(StructureType type) {
        return switch (type) {
            case SOLAR_ARRAY -> SOLAR;
            case BATTERY -> STORAGE;
            case FUSION_REACTOR -> FUSION;
            default -> null;
        };
    }
}
