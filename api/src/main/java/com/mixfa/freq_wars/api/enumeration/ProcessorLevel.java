package com.mixfa.freq_wars.api.enumeration;

import com.mixfa.freq_wars.api.utils.Utils;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum ProcessorLevel {
    LEVEL_1(1f),
    LEVEL_2(1.5f),
    LEVEL_3(2f);

    public final float ioMultiplier;

    public ProcessorLevel nextLevel() {
        return Utils.next(values(), ordinal());
    }
}