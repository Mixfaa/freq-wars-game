package com.mixfa.freq_wars.api.model;

import lombok.Getter;
import lombok.experimental.Accessors;


@Getter
@Accessors(fluent = true)
public enum WorldMapComponentType {
    EMPTY(0.1f, 0.1f, 0.15f, 1),
    ENEMY_SPAWNER(0.35f, 0.1f, 0.1f, 1),
    OBSTACLE(0.35f, 0.35f, 0.35f, 1),
    ORE_ALPHA(0.2f, 0.8f, 0.2f, 1),
    ORE_BETA(0.2f, 0.2f, 0.8f, 1),
    ORE_GAMMA(0.8f, 0.2f, 0.2f, 1);

    private final float colorRed;
    private final float coloGreen;
    private final float colorBlue;
    private final float colorAlpha;

    WorldMapComponentType(float r, float g, float b, float a) {
        this.colorRed = r;
        this.coloGreen = g;
        this.colorBlue = b;
        this.colorAlpha = a;
    }
}
