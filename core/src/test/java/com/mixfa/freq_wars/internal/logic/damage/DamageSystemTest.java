package com.mixfa.freq_wars.internal.logic.damage;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.core.function.DamageScaleFunction;
import com.mixfa.freq_wars.internal.logic.core.function.EntityDamagePredicate;
import com.mixfa.freq_wars.internal.logic.damage.component.DamageComponent;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.jammer.component.JammerComponent;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.spatial.SpatialQuery;
import com.mixfa.freq_wars.internal.logic.spatial.WorldSpatialIndex;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DamageSystemTest {
    @Test
    void hitsUnarmedOpponentsAcrossZeroDegreesButSparesAllies() {
        var engine = new Engine();
        var spatial = new WorldSpatialIndex(engine);
        var damage = new DamageSystem(spatial);
        engine.addSystem(damage);
        var source = new Entity();
        source.flags = Flags.ENEMY_ENTITY;
        var jammer = new JammerComponent();
        jammer.angle = 340;
        source.add(jammer).add(PositionComponent.entity(0, 0))
                .add(new DamageComponent(20, 10, DamageScaleFunction.LinearDamageScaleFunction.getInstance(),
                        EntityDamagePredicate.JammerDamagePredicate.instance));
        engine.addEntity(source);
        var target = addTarget(engine, Flags.PLAYER_ENTITY, 5, 0);
        var ally = addTarget(engine, Flags.ENEMY_ENTITY, 5, 0);
        var outside = addTarget(engine, Flags.PLAYER_ENTITY, 0, 5);
        for (int i = 0; i < 64; i++) addTarget(engine, Flags.PLAYER_ENTITY, 2000 + i, 0);
        // Force the pre-movement grid to be built, then move a target across cells.
        var moving = PositionComponent.entity(2000, 0);
        var movedHealth = new HealthComponent(100, 100);
        var movedTarget = new Entity().add(moving).add(movedHealth);
        movedTarget.flags = Flags.PLAYER_ENTITY;
        engine.addEntity(movedTarget);
        spatial.refreshTargets();
        assertFalse(spatial.players.query(0, 0, 10, false, new SpatialQuery()).contains(movedTarget));
        moving.x = 5;

        damage.processLogic(1);
        assertEquals(90, movedHealth.health);
        assertEquals(90, target.health);
        assertEquals(100, ally.health);
        assertEquals(100, outside.health);
    }

    private HealthComponent addTarget(Engine engine, int flags, float x, float y) {
        var entity = new Entity();
        entity.flags = flags;
        var health = new HealthComponent(100, 100);
        engine.addEntity(entity.add(health).add(PositionComponent.entity(x, y)));
        return health;
    }
}
