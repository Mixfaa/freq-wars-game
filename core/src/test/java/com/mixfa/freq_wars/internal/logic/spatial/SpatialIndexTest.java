package com.mixfa.freq_wars.internal.logic.spatial;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.utils.Utils;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class SpatialIndexTest {
    @Test
    void matchesExhaustiveScanAfterMotionRemovalAndGrowth() {
        var random = new Random(1729);
        var index = new SpatialIndex();
        var candidates = new SpatialQuery();
        var entities = new ArrayList<Entity>();
        for (int size : new int[]{0, 15, 32, 33, 1300, 500, 1}) {
            while (entities.size() < size)
                entities.add(new Entity().add(PositionComponent.entity(0, 0)));
            entities.subList(size, entities.size()).clear();
            index.clear();
            for (Entity entity : entities) {
                var pos = PositionComponent.mapper.get(entity);
                pos.x = random.nextInt(-150, 4300);
                pos.y = random.nextInt(-150, 4300);
                index.add(entity);
            }
            for (int n = 0; n < 100; n++) {
                int x = random.nextInt(-150, 4300);
                int y = random.nextInt(-150, 4300);
                int radius = random.nextInt(1, 600);
                var expected = new ArrayList<Entity>();
                for (var entity : entities) {
                    var p = PositionComponent.mapper.get(entity);
                    if (Utils.distance(x, y, p.x, p.y) <= radius) expected.add(entity);
                }
                var results = new ArrayList<Entity>();
                for (var entity : index.query(x, y, radius, true, candidates)) {
                    var p = PositionComponent.mapper.get(entity);
                    if (Utils.distance(x, y, p.x, p.y) <= radius) results.add(entity);
                }
                assertEquals(expected, results);
            }
        }
    }

    @Test
    void queriesOnTheSameIndexCanBeInterleaved() {
        var index = new SpatialIndex();
        var first = new Entity().add(PositionComponent.entity(0, 0));
        var second = new Entity().add(PositionComponent.entity(1, 1));
        index.add(first);
        index.add(second);
        for (int i = 0; i < 100; i++)
            index.add(new Entity().add(PositionComponent.entity(2000, 2000)));

        var nearby = index.query(0, 0, 8, true, new SpatialQuery()).iterator();
        assertSame(first, nearby.next());
        var other = new SpatialQuery();
        assertEquals(100, index.query(2000, 2000, 8, false, other).size());
        assertEquals(102, index.query(2000, 2000, 8, true, other).size());
        assertSame(second, nearby.next());
        assertFalse(nearby.hasNext());
    }

    @Test
    void includesExactBoundaryAndSkipsDistantCells() {
        var index = new SpatialIndex();
        var candidates = new SpatialQuery();
        var boundary = new Entity().add(PositionComponent.entity(256, 128));
        index.add(boundary);
        for (int i = 0; i < 100; i++)
            index.add(new Entity().add(PositionComponent.entity(2000, 2000)));
        assertEquals(1, index.query(128, 128, 128, false, candidates).size());
        assertSame(boundary, candidates.getFirst());
    }
}
