package com.mixfa.freq_wars.internal.logic.damage;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.enumeration.StructureType;
import com.mixfa.freq_wars.api.time.TickClock;
import com.mixfa.freq_wars.internal.logic.controlunit.ControlUnitComponent;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.core.function.DamageScaleFunction;
import com.mixfa.freq_wars.internal.logic.core.function.EntityDamagePredicate;
import com.mixfa.freq_wars.internal.logic.damage.component.DamageComponent;
import com.mixfa.freq_wars.internal.logic.events.GameEvents;
import com.mixfa.freq_wars.internal.logic.health.HealthSystem;
import com.mixfa.freq_wars.internal.logic.health.component.HealingComponent;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.jammer.component.JammerComponent;
import com.mixfa.freq_wars.internal.logic.map.MapSystem;
import com.mixfa.freq_wars.internal.logic.map.WorldMapTile;
import com.mixfa.freq_wars.internal.logic.position.PositionType;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.radar.RadarSystem;
import com.mixfa.freq_wars.internal.logic.radar.component.RadarComponent;
import com.mixfa.freq_wars.internal.logic.resouceConsuming.component.ResourceConsumerComponent;
import com.mixfa.freq_wars.internal.logic.spatial.SpatialQuery;
import com.mixfa.freq_wars.internal.logic.spatial.WorldSpatialIndex;
import com.mixfa.freq_wars.internal.logic.structure.StructureSystem;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Map;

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

    @Test
    void jammersConsumeAmmoOnlyWhenAttackingAndRespectEnabledAndHealthState() {
        var engine = new Engine();
        var spatial = new WorldSpatialIndex(engine);
        var damage = new DamageSystem(spatial);
        var structures = new StructureSystem(null, null, new GameEvents());
        engine.addSystem(damage);

        var jammer = new Entity();
        jammer.flags = Flags.PLAYER_ENTITY;
        var stock = new StructureComponent(StructureType.PORTABLE_JAMMER, null, null);
        stock.resources.put(ResourceType.NOISE_CAPSULE, 5L);
        var control = new ControlUnitComponent();
        var health = new HealthComponent(100, 100);
        var consumer = new ResourceConsumerComponent(
                jammer, Map.of(ResourceType.NOISE_CAPSULE, 1L), TickClock.of(2), structures);
        jammer.add(stock).add(control).add(health).add(consumer)
                .add(PositionComponent.entity(0, 0))
                .add(new DamageComponent(20, 10, DamageScaleFunction.LinearDamageScaleFunction.getInstance(),
                        EntityDamagePredicate.SimpleRadiusDamagePredicate.instance));
        engine.addEntity(jammer);

        // Idle with no enemies: zero ammo consumed across multiple cycles.
        for (int i = 0; i < 10; i++) damage.processLogic(1f);
        assertEquals(5L, stock.resources.get(ResourceType.NOISE_CAPSULE));

        // Enemy enters range: consumes immediately on first tick and deals damage.
        var enemyHealth = addTarget(engine, Flags.ENEMY_ENTITY, 5, 0);
        damage.processLogic(1f);
        assertEquals(4L, stock.resources.get(ResourceType.NOISE_CAPSULE));
        assertEquals(90f, enemyHealth.health, 0.01f);

        // Unpowered / disabled jammer deals no damage and consumes no ammo.
        control.powerLost = true;
        damage.processLogic(1f);
        damage.processLogic(1f);
        assertEquals(4L, stock.resources.get(ResourceType.NOISE_CAPSULE));
        assertEquals(90f, enemyHealth.health, 0.01f);

        // Broken jammer (<15% HP) deals no damage and consumes no ammo.
        control.powerLost = false;
        health.health = 10f;
        damage.processLogic(1f);
        damage.processLogic(1f);
        assertEquals(4L, stock.resources.get(ResourceType.NOISE_CAPSULE));
        assertEquals(90f, enemyHealth.health, 0.01f);
    }

    @Test
    void healersAndRadarsSkipConsumptionWhenIdleOrBroken() {
        var engine = new Engine();
        var map = new MapSystem();
        var terrain = new WorldMapTile[10][10];
        for (var col : terrain) Arrays.fill(col, WorldMapTile.empty());
        map.getWorldMapComponent().init(terrain, 1);

        var structures = new StructureSystem(map, null, new GameEvents());
        var healthSystem = new HealthSystem(map);
        var spatial = new WorldSpatialIndex(engine);
        var radarSystem = new RadarSystem(spatial);
        engine.addSystem(map);
        engine.addSystem(healthSystem);
        engine.addSystem(radarSystem);

        // Healer at (2, 2) and ally structure at (3, 2).
        var healer = new Entity();
        healer.flags = Flags.PLAYER_ENTITY;
        var healerStock = new StructureComponent(StructureType.HEALER, null, null);
        healerStock.resources.put(ResourceType.REPAIR_PATCH, 3L);
        var healerHealth = new HealthComponent(100, 100);
        healer.add(healerStock)
                .add(new ControlUnitComponent())
                .add(healerHealth)
                .add(new HealingComponent(10f, 128f))
                .add(PositionComponent.tile(2, 2, PositionType.STATIC))
                .add(new ResourceConsumerComponent(
                        healer, Map.of(ResourceType.REPAIR_PATCH, 1L), TickClock.of(2), structures));
        engine.addEntity(healer);
        ((WorldMapTile.EntityContainerControl) map.getWorldMap()[2][2]).set(healer);

        var ally = new Entity();
        ally.flags = Flags.PLAYER_ENTITY;
        var allyHealth = new HealthComponent(100, 100);
        ally.add(allyHealth).add(PositionComponent.tile(3, 2, PositionType.STATIC));
        engine.addEntity(ally);
        ((WorldMapTile.EntityContainerControl) map.getWorldMap()[3][2]).set(ally);

        // Nearby ally is full HP -> healer stays idle and saves repair patches.
        for (int i = 0; i < 12; i++) healthSystem.processEntityLogic(healer, 1f);
        assertEquals(3L, healerStock.resources.get(ResourceType.REPAIR_PATCH));

        // Ally takes damage, but healer itself is broken (<15% HP) -> no patch consumed, no healing.
        allyHealth.health = 50f;
        healerHealth.health = 10f;
        healthSystem.processEntityLogic(healer, 1f);
        assertEquals(3L, healerStock.resources.get(ResourceType.REPAIR_PATCH));
        assertEquals(50f, allyHealth.health, 0.01f);

        // Restore healer health -> consumes 1 patch immediately and heals ally.
        healerHealth.health = 100f;
        healthSystem.processEntityLogic(healer, 1f);
        assertEquals(2L, healerStock.resources.get(ResourceType.REPAIR_PATCH));
        assertEquals(60f, allyHealth.health, 0.01f);

        // Broken radar (<15% HP) does not consume radar pulses.
        var radar = new Entity();
        radar.flags = Flags.PLAYER_ENTITY;
        var radarStock = new StructureComponent(StructureType.RADAR, null, null);
        radarStock.resources.put(ResourceType.RADAR_PULSE, 4L);
        radar.add(radarStock)
                .add(new ControlUnitComponent())
                .add(new HealthComponent(10, 100))
                .add(new RadarComponent(radar))
                .add(PositionComponent.tile(5, 5, PositionType.STATIC))
                .add(new ResourceConsumerComponent(
                        radar, Map.of(ResourceType.RADAR_PULSE, 1L), TickClock.of(1), structures));
        engine.addEntity(radar);
        radarSystem.processEntityLogic(radar, 1f / 60f);
        assertEquals(4L, radarStock.resources.get(ResourceType.RADAR_PULSE));
    }
}
