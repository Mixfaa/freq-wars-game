package com.mixfa.freq_wars.api.model;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum ProcessorLevel {
    LEVEL_1(1f),
    LEVEL_2(2.5f),
    LEVEL_3(4f);

    public final float ioMultiplier;

    public ProcessorLevel nextLevel() {
        return Utils.next(values(), ordinal());
    }
}
