package com.mixfa.freq_wars.internal.logic.enemy;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.enumeration.EnemyType;
import com.mixfa.freq_wars.api.enumeration.StructureType;
import com.mixfa.freq_wars.internal.logic.core.EntityFactory;
import com.mixfa.freq_wars.internal.logic.damage.component.DamageComponent;
import com.mixfa.freq_wars.internal.logic.enemy.component.EnemyComponent;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.logic.LogicContextSystem;
import com.mixfa.freq_wars.internal.logic.moving.MovingSystem;
import com.mixfa.freq_wars.internal.logic.moving.component.MovableComponent;
import com.mixfa.freq_wars.internal.logic.position.PositionType;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.spatial.WorldSpatialIndex;
import com.mixfa.freq_wars.internal.logic.structure.MapSystem;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.WorldMapTile;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class EnemySystemTest {
    private final Engine engine = new Engine();
    private final EntityFactory entities = new EntityFactory();
    private final MapSystem map = new MapSystem();

    EnemySystemTest() {
        var terrain = new WorldMapTile[20][20];
        for (var column : terrain) Arrays.fill(column, WorldMapTile.empty());
        Arrays.fill(terrain[10], WorldMapTile.obstacle());
        map.getWorldMapComponent().init(terrain, 1);
        var context = new LogicContextSystem();
        engine.addSystem(context);
        engine.addSystem(new EnemySystem(entities, map, context));
        engine.addSystem(new MovingSystem(map, new WorldSpatialIndex(engine)));
    }

    private Entity structure(int x, StructureType type) {
        var entity = entities.createPlayerEntity(0)
                .add(PositionComponent.tile(x, 1, PositionType.STATIC))
                .add(new StructureComponent(type, null, null))
                .add(HealthComponent.forStructure());
        engine.addEntity(entity);
        return entity;
    }

    static Entity enemy(EntityFactory factory, boolean flying, float x, float y) {
        return factory.createEnemyEntity().add(PositionComponent.entity(x, y))
                .add(new EnemyComponent(flying ? EnemyType.DRONE_1 : EnemyType.ROBOT, new DefaultEnemyLogic()))
                .add(new MovableComponent(64, flying)).add(HealthComponent.forStructure())
                .add(new DamageComponent(10, 96, null, null));
    }

    @Test
    void groundIgnoresDisconnectedTargetsAndAirCanCross() {
        var ground = enemy(entities, false, 48, 48);
        var drone = enemy(entities, true, 48, 48);
        engine.addEntity(ground);
        engine.addEntity(drone);
        var reachable = structure(4, StructureType.MINER);
        var isolated = structure(11, StructureType.JAMMER);
        engine.update(1f / 60);
        assertSame(reachable, EnemyComponent.mapper.get(ground).target.entity);
        assertSame(isolated, EnemyComponent.mapper.get(drone).target.entity);
    }

    @Test
    void retainsCloseScoresButReactsToThreatsAndInvalidTargets() {
        var unit = enemy(entities, false, 48, 48);
        engine.addEntity(unit);
        var ai = EnemyComponent.mapper.get(unit);
        var original = structure(7, StructureType.MINER);
        engine.update(1f / 60);
        var alternate = structure(6, StructureType.MINER);
        for (int i = 0; i < 30; i++) engine.update(1f / 60);
        assertSame(original, ai.target.entity);
        var jammer = structure(8, StructureType.JAMMER);
        for (int i = 0; i < 30; i++) engine.update(1f / 60);
        assertSame(jammer, ai.target.entity);
        HealthComponent.mapper.get(jammer).health = 0;
        engine.update(1f / 60);
        assertSame(alternate, ai.target.entity);
        engine.removeEntity(alternate);
        engine.update(1f / 60);
        assertSame(original, ai.target.entity);
        for (int i = 0; i < 150; i++) engine.update(1f / 60);
        assertEquals(EnemyComponent.State.ATTACKING, ai.state);
        assertEquals(32, ai.target.x - PositionComponent.mapper.get(unit).x, 0.01);
        engine.removeEntity(original);
        engine.update(1f / 60);
        assertEquals(EnemyComponent.State.SEARCHING, ai.state);
    }
}
