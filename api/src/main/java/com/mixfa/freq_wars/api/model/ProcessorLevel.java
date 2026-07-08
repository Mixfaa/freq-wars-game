package com.mixfa.freq_wars.api.model;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum ProcessorLevel {
    LEVEL_1(1f),
    LEVEL_2(1.7f),
    LEVEL_3(2.5f);

    public final float ioMultipler;

    public ProcessorLevel nextLevel() {
        return switch (this) {
            case LEVEL_1 -> LEVEL_2;
            case LEVEL_2 -> LEVEL_3;
            case LEVEL_3 -> null;
        };
    }
}
