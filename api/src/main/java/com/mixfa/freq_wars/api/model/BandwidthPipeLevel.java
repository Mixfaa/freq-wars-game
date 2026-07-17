package com.mixfa.freq_wars.api.model;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum BandwidthPipeLevel {
    LEVEL_1(100),
    LEVEL_2(500),
    LEVEL_3(1000);

    public final int bandwidth;

    public BandwidthPipeLevel nextLevel() {
        return Utils.next(values(), ordinal());
    }
}
