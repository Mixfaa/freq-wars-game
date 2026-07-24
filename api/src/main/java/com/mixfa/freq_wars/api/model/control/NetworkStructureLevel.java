package com.mixfa.freq_wars.api.model.control;

import com.mixfa.freq_wars.api.model.Utils;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum NetworkStructureLevel {
    LEVEL_1(5),
    LEVEL_2(15),
    LEVEL_3(30),
    LEVEL_4(50);

    public final int throughput;

    public NetworkStructureLevel nextLevel() {
        return Utils.next(values(), ordinal());
    }
}
