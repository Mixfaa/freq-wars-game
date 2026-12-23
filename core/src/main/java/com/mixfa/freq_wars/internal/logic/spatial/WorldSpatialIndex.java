package com.mixfa.freq_wars.internal.logic.spatial;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.utils.ImmutableArray;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.damage.component.DamageComponent;
import com.mixfa.freq_wars.internal.logic.enemy.component.EnemyComponent;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.moving.component.MovableComponent;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;

/** Simulation-owned indexes. Refresh the relevant population before its query phase. */
public final class WorldSpatialIndex {
    private static final Family RADAR_ENEMIES = Family.all(EnemyComponent.class,
            PositionComponent.class, DamageComponent.class).get();
    private static final Family TARGETS = Family.all(PositionComponent.class, HealthComponent.class).get();

    private final Engine engine;
    public final SpatialIndex enemies = new SpatialIndex();
    public final SpatialIndex players = new SpatialIndex();
    private final SpatialIndex air = new SpatialIndex(1);
    private final SpatialIndex ground = new SpatialIndex(1);

    public WorldSpatialIndex(Engine engine) {
        this.engine = engine;
    }

    public void refreshTargets() {
        enemies.clear();
        players.clear();
        // Ordered radar queries must follow the radar family's own Ashley iteration order.
        for (Entity entity : engine.getEntitiesFor(RADAR_ENEMIES)) {
            if (Flags.isEnemy(entity) && HealthComponent.mapper.has(entity)) enemies.add(entity);
        }
        for (Entity entity : engine.getEntitiesFor(TARGETS)) {
            if (Flags.isEnemy(entity)) {
                if (!RADAR_ENEMIES.matches(entity)) enemies.add(entity);
            } else if (Flags.isPlayerEntity(entity)) {
                players.add(entity);
            }
        }
    }

    /** The enemy index already guarantees enemy affiliation, position and health. */
    public static boolean isRadarTarget(Entity enemy) {
        return RADAR_ENEMIES.matches(enemy);
    }

    public void refreshMovers(ImmutableArray<Entity> movers) {
        air.clear();
        ground.clear();
        for (int i = 0; i < movers.size(); i++) {
            Entity entity = movers.get(i);
            movers(MovableComponent.mapper.get(entity).isFlying).add(entity);
        }
    }

    public SpatialIndex movers(boolean flying) {
        return flying ? air : ground;
    }
}
