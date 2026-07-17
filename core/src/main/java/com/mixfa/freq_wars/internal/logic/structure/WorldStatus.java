package com.mixfa.freq_wars.internal.logic.structure;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.internal.logic.structure.component.WorldMapTile;

public record WorldStatus(int x, int y, boolean fullyClean, boolean mapClean, boolean entityClean, WorldMapTile mapTile,
                Entity entity) {
}