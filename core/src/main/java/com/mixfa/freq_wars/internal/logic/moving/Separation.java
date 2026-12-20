package com.mixfa.freq_wars.internal.logic.moving;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.utils.ImmutableArray;
import com.mixfa.freq_wars.api.core.GameConstants;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.moving.component.MovableComponent;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.spatial.SpatialIndex;

/** Compute steering before any positions change, so iteration order cannot move a neighbor early. */
final class Separation {
    private static final float SPACING = GameConstants.TILE_WIDTH * 0.75f;
    // Below 1 so repulsion alone cannot cancel progress toward the next waypoint.
    private static final float MAX_FORCE = 0.65f;
    private static final double GOLDEN_ANGLE = Math.PI * (3 - Math.sqrt(5));
    private final SpatialIndex air = new SpatialIndex(1);
    private final SpatialIndex ground = new SpatialIndex(1);

    void update(ImmutableArray<Entity> movers) {
        air.clear();
        ground.clear();
        for (int i = 0; i < movers.size(); i++) {
            Entity entity = movers.get(i);
            (MovableComponent.mapper.get(entity).isFlying ? air : ground).add(entity);
        }
        for (int i = 0; i < movers.size(); i++) {
            Entity entity = movers.get(i);
            var motion = MovableComponent.mapper.get(entity);
            steer(entity, motion, motion.isFlying ? air : ground, i);
        }
    }

    private void steer(Entity entity, MovableComponent motion, SpatialIndex index, int ordinal) {
        var p = PositionComponent.mapper.get(entity);
        float x = 0, y = 0;
        int count = index.sampleNeighbors(p.x, p.y, SPACING);
        for (int i = 0; i < count; i++) {
            Entity other = index.candidate(i);
            if (other == entity) continue;
            var q = PositionComponent.mapper.get(other);
            float dx = p.x - q.x;
            float dy = p.y - q.y;
            float squared = dx * dx + dy * dy;
            if (squared >= SPACING * SPACING) continue;
            if (squared < 0.0001f) {
                // Coincident spawns have no direction. Fan them out deterministically.
                int id = Flags.extractId(entity.flags);
                double angle = (id == 0 ? ordinal : id) * GOLDEN_ANGLE;
                x += (float) Math.cos(angle);
                y += (float) Math.sin(angle);
                break;
            }
            float force = 1f / (float) Math.sqrt(squared) - 1f / SPACING;
            x += dx * force;
            y += dy * force;
        }
        float magnitude = (float) Math.sqrt(x * x + y * y);
        float scale = magnitude > MAX_FORCE ? MAX_FORCE / magnitude : 1f;
        motion.separationX = x * scale;
        motion.separationY = y * scale;
    }
}
