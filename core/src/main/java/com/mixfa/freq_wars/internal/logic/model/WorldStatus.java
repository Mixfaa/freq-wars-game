package com.mixfa.freq_wars.internal.logic.model;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.model.WorldMapComponentType;

public record WorldStatus(
        int x, int y, boolean fullyClean, boolean mapClean, boolean entityClean, WorldMapComponentType mapType,
        Entity entity
) {
}