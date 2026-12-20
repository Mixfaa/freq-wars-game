package com.mixfa.freq_wars.internal.logic.logic;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.enumeration.StructureType;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;

import java.util.List;

public interface LogicContext {
    List<StructureInfo> structureInfoList();

    /** Structures are stationary. Keep their coordinates and health for cheap target evaluations. */
    final class StructureInfo {
        public final Entity entity;
        public final int tileX, tileY;
        public final float x, y;
        public final StructureType type;
        public final HealthComponent health;
        boolean removed;

        StructureInfo(Entity entity, PositionComponent pos, StructureType type, HealthComponent health) {
            this.entity = entity;
            this.type = type;
            this.health = health;
            x = pos.x;
            y = pos.y;
            tileX = pos.tilePosX();
            tileY = pos.tilePosY();
        }

        public boolean isHealthy() {
            return !removed && health.isWorking();
        }
    }
}
