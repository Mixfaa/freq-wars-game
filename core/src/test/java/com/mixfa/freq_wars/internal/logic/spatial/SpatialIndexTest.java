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
                int count = index.query(x, y, radius, true);
                for (int i = 0; i < count; i++) {
                    var entity = index.candidate(i);
                    var p = PositionComponent.mapper.get(entity);
                    if (Utils.distance(x, y, p.x, p.y) <= radius) results.add(entity);
                }
                assertEquals(expected, results);
            }
        }
    }

    @Test
    void includesExactBoundaryAndSkipsDistantCells() {
        var index = new SpatialIndex();
        var boundary = new Entity().add(PositionComponent.entity(256, 128));
        index.add(boundary);
        for (int i = 0; i < 100; i++)
            index.add(new Entity().add(PositionComponent.entity(2000, 2000)));
        assertEquals(1, index.query(128, 128, 128, false));
        assertSame(boundary, index.candidate(0));
    }
}
