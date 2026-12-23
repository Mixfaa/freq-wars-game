package com.mixfa.freq_wars.internal.logic.enemy;

import com.badlogic.ashley.core.Engine;
import com.mixfa.freq_wars.api.enumeration.StructureType;
import com.mixfa.freq_wars.internal.logic.core.EntityFactory;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.logic.LogicContextSystem;
import com.mixfa.freq_wars.internal.logic.moving.MovingSystem;
import com.mixfa.freq_wars.internal.logic.position.PositionType;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.spatial.WorldSpatialIndex;
import com.mixfa.freq_wars.internal.logic.structure.MapSystem;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;

import java.util.Arrays;
import java.util.Random;

/** Headless AI and movement only, including target selection and steering. */
public final class NavigationBenchmark {
    private static void measure(int count, boolean clustered, boolean dispersedGoals) {
        var engine = new Engine();
        var entities = new EntityFactory();
        var map = new MapSystem();
        map.initialize(12345);
        var context = new LogicContextSystem();
        engine.addSystem(context);
        engine.addSystem(new EnemySystem(entities, map, context));
        engine.addSystem(new MovingSystem(map, new WorldSpatialIndex(engine)));
        var random = new Random(19);
        int spacing = dispersedGoals ? 6 : 1;
        int offset = 64 - spacing * 5;
        for (int i = 0; i < 100; i++) {
            engine.addEntity(entities.createPlayerEntity(0)
                    .add(PositionComponent.tile(offset + i % 10 * spacing, offset + i / 10 * spacing, PositionType.STATIC))
                    .add(new StructureComponent(dispersedGoals || i % 7 == 0 ? StructureType.JAMMER : StructureType.MINER, null, null))
                    .add(HealthComponent.forStructure()));
        }
        var grid = map.getWorldMapComponent().navigation();
        for (int i = 0; i < count; i++) {
            int x, y;
            int attempts = 0;
            do {
                if (++attempts > 1000) throw new IllegalStateException("Spawn unavailable");
                x = clustered ? 20 : random.nextInt(128);
                y = clustered ? 64 : random.nextInt(128);
            } while (!grid.reachable(grid.tile(x, y), grid.tile(64, 64)));
            engine.addEntity(EnemySystemTest.enemy(entities, i % 4 == 0, x * 32 + 16, y * 32 + 16));
        }
        long start = System.nanoTime();
        engine.update(1f / 60);
        long first = System.nanoTime() - start;
        for (int i = 0; i < 90; i++) engine.update(1f / 60);
        long[] times = new long[300];
        for (int i = 0; i < times.length; i++) {
            start = System.nanoTime();
            engine.update(1f / 60);
            times[i] = System.nanoTime() - start;
        }
        Arrays.sort(times);
        System.out.printf("%d units, clustered=%b, dispersed goals=%b, first %.2f ms, median %.2f ms, p95 %.2f ms%n",
                count, clustered, dispersedGoals, first / 1e6, times[150] / 1e6, times[284] / 1e6);
    }

    public static void main(String[] args) {
        measure(256, false, false);
        measure(1000, false, false);
        measure(4000, false, false);
        measure(4000, true, false);
        measure(4000, false, true);
    }
}
