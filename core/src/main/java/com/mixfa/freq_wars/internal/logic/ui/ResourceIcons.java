package com.mixfa.freq_wars.internal.logic.ui;

import com.mixfa.freq_wars.api.enumeration.ResourceType;

public final class ResourceIcons {
    private ResourceIcons() {}

    // Private-use glyphs in assets/fonts/resources.ttf, built by tools/resource_icons.py.
    public static String icon(ResourceType resource) {
        return switch (resource) {
            case HARDWARE_SCRAP -> "\uE000";
            case RAW_TRAFFIC -> "\uE001";
            case EXECUTABLE_CODE -> "\uE002";
            case CRYPTO_HASH -> "\uE003";
            case SEALED_IDENTITIES -> "\uE004";
            case RADAR_PULSE -> "\uE005";
            case NOISE_BURST -> "\uE006";
            case REPAIR_PATCH -> "\uE007";
            case NOISE_CAPSULE -> "\uE008";
            case METADATA -> "\uE009";
            case COMPILED_SCRIPT -> "\uE00A";
            case MALWARE -> "\uE00B";
            case DECRYPTED_MINDS -> "\uE00C";
            case PLATE -> "\uE00D";
            case WIRE -> "\uE00E";
            case COIL -> "\uE00F";
            case CIRCUIT_BOARD -> "\uE010";
            case CAPACITOR -> "\uE011";
            case LOGIC_CHIP -> "\uE012";
            case QUANTUM_CORE -> "\uE013";
        };
    }
}
