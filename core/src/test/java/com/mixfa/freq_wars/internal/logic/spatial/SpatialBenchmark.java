package com.mixfa.freq_wars.internal.logic.spatial;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.utils.Utils;

import java.util.Arrays;
import java.util.Random;

/** Repeatable local comparison, including the rebuild. Timing is deliberately outside CI assertions. */
public final class SpatialBenchmark {
    private final SpatialIndex index = new SpatialIndex();
    private final SpatialQuery candidates = new SpatialQuery();
    private final Entity[] targets;
    private final PositionComponent[] queries = new PositionComponent[256];

    private SpatialBenchmark(int size, int extent) {
        var random = new Random(1234);
        targets = new Entity[size];
        Arrays.setAll(targets, i -> new Entity().add(
                PositionComponent.entity(random.nextInt(extent), random.nextInt(extent))));
        Arrays.setAll(queries, i -> PositionComponent.entity(random.nextInt(extent), random.nextInt(extent)));
    }

    private int scan(boolean indexed, int radius, boolean ordered) {
        if (indexed) {
            index.clear();
            for (var target : targets) index.add(target);
        }
        int hits = 0;
        for (var center : queries) {
            int size = indexed ? index.query(center.x, center.y, radius, ordered, candidates).size() : targets.length;
            for (int i = 0; i < size; i++) {
                var entity = indexed ? candidates.get(i) : targets[i];
                if (Utils.distance(center, PositionComponent.mapper.get(entity)) <= radius) hits++;
            }
        }
        return hits;
    }

    private void measure(int radius, boolean ordered) {
        long[] direct = new long[21];
        long[] indexed = new long[21];
        for (int i = -15; i < direct.length; i++) {
            long start = System.nanoTime();
            int before = scan(false, radius, ordered);
            long mid = System.nanoTime();
            int after = scan(true, radius, ordered);
            long end = System.nanoTime();
            if (before != after) throw new AssertionError("Different hit counts");
            if (i >= 0) {
                direct[i] = mid - start;
                indexed[i] = end - mid;
            }
        }
        Arrays.sort(direct);
        Arrays.sort(indexed);
        System.out.printf("%d targets, radius %d, ordered=%b: direct %.1f us, indexed %.1f us%n",
                targets.length, radius, ordered, direct[10] / 1000., indexed[10] / 1000.);
    }

    public static void main(String[] args) {
        for (int extent : new int[]{4096, 512}) {
            System.out.println("Area width " + extent);
            for (int size : new int[]{16, 256, 4096}) {
                var benchmark = new SpatialBenchmark(size, extent);
                benchmark.measure(96, false);
                benchmark.measure(496, true);
            }
        }
    }
}
