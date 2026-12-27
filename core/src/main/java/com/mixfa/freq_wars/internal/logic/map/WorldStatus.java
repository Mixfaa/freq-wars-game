package com.mixfa.freq_wars.internal.logic.map;

import com.badlogic.ashley.core.Entity;

public record WorldStatus(int x, int y, boolean fullyClean, boolean mapClean, boolean entityClean, WorldMapTile mapTile,
                Entity entity) {
}
