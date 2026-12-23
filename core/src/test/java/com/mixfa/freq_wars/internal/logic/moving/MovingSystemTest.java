package com.mixfa.freq_wars.internal.logic.moving;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.internal.logic.moving.component.MovableComponent;
import com.mixfa.freq_wars.internal.logic.moving.component.VelocityComponent;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.spatial.WorldSpatialIndex;
import com.mixfa.freq_wars.internal.logic.structure.MapSystem;
import com.mixfa.freq_wars.internal.logic.structure.component.WorldMapTile;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static com.mixfa.freq_wars.internal.logic.moving.component.MovableComponent.State.*;
import static org.junit.jupiter.api.Assertions.*;

class MovingSystemTest {
    private final MapSystem map = new MapSystem();
    private final Engine engine = new Engine();
    private final WorldMapTile[][] tiles = new WorldMapTile[10][10];

    MovingSystemTest() {
        for (var column : tiles) Arrays.fill(column, WorldMapTile.empty());
        map.getWorldMapComponent().init(tiles, 1);
        engine.addSystem(new MovingSystem(map, new WorldSpatialIndex(engine)));
    }

    private Entity mover(boolean flying, float speed, float x, float y) {
        var motion = new MovableComponent(speed, flying);
        motion.setTarget(x, y);
        var e = new Entity().add(PositionComponent.entity(16, 16)).add(motion);
        engine.addEntity(e);
        return e;
    }

    @Test
    void carriesBudgetThroughMultipleWaypointsAndStopsAtExactDestination() {
        var e = mover(false, 100, 179, 16);
        engine.update(1);
        var p = PositionComponent.mapper.get(e);
        var velocity = VelocityComponent.mapper.get(e);
        assertEquals(116, p.x);
        assertEquals(16, velocity.previousX);
        assertEquals(100, velocity.x);
        engine.update(1);
        assertEquals(ARRIVED, MovableComponent.mapper.get(e).state);
        assertEquals(179, p.x);
        assertEquals(63, velocity.x);
        engine.update(1);
        assertEquals(0, velocity.x);
        assertEquals(179, velocity.previousX);
    }

    @Test
    void newTerrainInvalidatesRouteAndReleasesUnreachableUnit() {
        var e = mover(false, 64, 144, 16);
        engine.update(0.1f);
        for (int y = 0; y < tiles.length; y++) tiles[1][y] = WorldMapTile.obstacle();
        map.getWorldMapComponent().init(tiles, 2);
        engine.update(1);
        assertEquals(UNREACHABLE, MovableComponent.mapper.get(e).state);
        assertEquals(0, VelocityComponent.mapper.get(e).x);
        tiles[1][1] = WorldMapTile.empty();
        map.getWorldMapComponent().terrainChanged();
        for (int i = 0; i < 300; i++) {
            engine.update(1f / 60);
            var p = PositionComponent.mapper.get(e);
            assertFalse(tiles[p.tilePosX()][p.tilePosY()].isObstacle());
        }
        assertEquals(ARRIVED, MovableComponent.mapper.get(e).state);
    }

    @Test
    void separatesCoincidentMoversWithoutInterferingWithOtherLayers() {
        var a = mover(false, 32, 240, 16);
        var b = mover(false, 32, 240, 16);
        var drone = mover(true, 32, 240, 16);
        for (int i = 0; i < 30; i++) engine.update(1f / 60);
        var p = PositionComponent.mapper.get(a);
        var q = PositionComponent.mapper.get(b);
        assertTrue(Math.hypot(p.x - q.x, p.y - q.y) > 3);
        assertEquals(16, PositionComponent.mapper.get(drone).y);
        assertEquals(32f, PositionComponent.mapper.get(drone).x, 0.001f);
    }

    @Test
    void attackingUnitsCanLeaveExactOverlapWithoutExceedingSpeedOrRange() {
        var a = mover(false, 32, 16, 16);
        var b = mover(false, 32, 16, 16);
        MovableComponent.mapper.get(a).arrivalRadius = 16;
        MovableComponent.mapper.get(b).arrivalRadius = 16;
        for (int i = 0; i < 120; i++) {
            engine.update(1f / 60);
            var velocity = VelocityComponent.mapper.get(a);
            assertTrue(Math.hypot(velocity.x, velocity.y) <= 32.01f);
        }
        var p = PositionComponent.mapper.get(a);
        var q = PositionComponent.mapper.get(b);
        assertTrue(Math.hypot(p.x - q.x, p.y - q.y) > 5);
        assertTrue(Math.hypot(p.x - 16, p.y - 16) <= 16.001);
    }

    @Test
    void accelerationIsOptionalAndOriginIsAValidTarget() {
        var drone = mover(true, 100, 0, 0);
        var m = MovableComponent.mapper.get(drone);
        m.acceleration = 20;
        engine.update(0.1f);
        var v = VelocityComponent.mapper.get(drone);
        assertEquals(2, Math.hypot(v.x, v.y), 0.001);
        for (int i = 0; i < 60; i++) engine.update(0.1f);
        assertEquals(ARRIVED, m.state);
        assertEquals(0, PositionComponent.mapper.get(drone).x);
    }
}
