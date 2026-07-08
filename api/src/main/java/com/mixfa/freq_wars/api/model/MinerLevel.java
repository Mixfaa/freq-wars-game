package com.mixfa.freq_wars.api.model;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum MinerLevel {
    LEVEL_1(10),
    LEVEL_2(50),
    LEVEL_3(100);

    public final int extractionRate;

    public MinerLevel nextLevel() {
        return switch (this) {
            case LEVEL_1 -> LEVEL_2;
            case LEVEL_2 -> LEVEL_3;
            case LEVEL_3 -> null;
        };
    }
}