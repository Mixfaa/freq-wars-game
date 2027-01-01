package com.mixfa.freq_wars.internal.logic.enemy;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.mixfa.freq_wars.api.core.GameConstants;
import com.mixfa.freq_wars.api.core.WorkloadProvider;
import com.mixfa.freq_wars.api.enumeration.EnemyType;
import com.mixfa.freq_wars.api.enumeration.StructureType;
import com.mixfa.freq_wars.internal.logic.core.EntityFactory;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.damage.component.DamageComponent;
import com.mixfa.freq_wars.internal.logic.enemy.component.EnemyComponent;
import com.mixfa.freq_wars.internal.logic.events.GameEvent;
import com.mixfa.freq_wars.internal.logic.events.GameEvents;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.logic.LogicContextSystem;
import com.mixfa.freq_wars.internal.logic.moving.MovingSystem;
import com.mixfa.freq_wars.internal.logic.moving.component.MovableComponent;
import com.mixfa.freq_wars.internal.logic.position.PositionType;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.spatial.WorldSpatialIndex;
import com.mixfa.freq_wars.internal.logic.map.MapSystem;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.map.WorldMapTile;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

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

    @Test
    void wavesTriggerByEmissionThresholdAndEscalateInsteadOfTimer() {
        var waveEngine = new Engine();
        var waveEntities = new EntityFactory();
        var waveMap = new MapSystem();
        var terrain = new WorldMapTile[20][20];
        for (var column : terrain) Arrays.fill(column, WorldMapTile.empty());
        terrain[1][1] = WorldMapTile.enemySpawner();
        waveMap.getWorldMapComponent().init(terrain, 1);

        var loads = new HashMap<Integer, Float>();
        WorkloadProvider workload = new WorkloadProvider() {
            @Override public float loadOf(int structId) { return loads.getOrDefault(structId, 0f); }
            @Override public void historyOf(int structId, float[] history) { Arrays.fill(history, loadOf(structId)); }
        };
        var events = new GameEvents();
        var triggered = new ArrayList<GameEvent.EmissionWaveTriggered>();
        events.subscribe(GameEvent.EmissionWaveTriggered.class, triggered::add);

        var context = new LogicContextSystem();
        var enemySystem = new EnemySystem(waveEntities, waveMap, context, workload, events, 50f, 40f);
        waveEngine.addSystem(context);
        waveEngine.addSystem(enemySystem);
        var enemies = waveEngine.getEntitiesFor(Family.all(EnemyComponent.class).get());

        // Add a Fusion Reactor (base emission 40) running at 100% load: below 50 limit.
        var reactor1 = waveEntities.createPlayerEntity(0)
                .add(PositionComponent.tile(10, 10, PositionType.STATIC))
                .add(new StructureComponent(StructureType.FUSION_REACTOR, null, null))
                .add(HealthComponent.forStructure());
        waveEngine.addEntity(reactor1);
        loads.put(Flags.extractId(reactor1.flags), 1f);

        // Even after 700 simulated seconds (past the old 666s timer), no wave spawns while below limit.
        for (int i = 0; i < 700 * GameConstants.TICKS_PER_SECOND; i++) waveEngine.update(1f / 60);
        assertEquals(0, enemies.size());
        assertEquals(0, enemySystem.waveNumber());
        assertEquals(50f, enemySystem.emissionLimit());
        assertEquals(40f, enemySystem.currentEmission(), 0.01f);
        assertTrue(triggered.isEmpty());

        // Add a Processor (base emission 10) -> total 50 hits limit X=50 -> limit becomes X+a=90.
        var cpu = waveEntities.createPlayerEntity(0)
                .add(PositionComponent.tile(11, 10, PositionType.STATIC))
                .add(new StructureComponent(StructureType.PROCESSOR, null, null))
                .add(HealthComponent.forStructure());
        waveEngine.addEntity(cpu);
        loads.put(Flags.extractId(cpu.flags), 1f);

        for (int i = 0; i < GameConstants.TICKS_PER_SECOND; i++) waveEngine.update(1f / 60);
        assertEquals(1, enemySystem.waveNumber());
        assertEquals(90f, enemySystem.emissionLimit());
        assertEquals(1, triggered.size());
        assertEquals(new GameEvent.EmissionWaveTriggered(1, 50f, 90f, 1, 1), triggered.getFirst());
        assertEquals(1, enemies.size()); // first burst spawns immediately

        // Remaining 3 bursts spawn over the next 30 seconds (every 10 seconds).
        for (int i = 0; i < 30 * GameConstants.TICKS_PER_SECOND; i++) waveEngine.update(1f / 60);
        assertEquals(EnemySystem.WAVE_BURSTS, enemies.size());
        assertFalse(enemySystem.waveActive());

        // Fluctuating below 90 does not re-trigger wave 1.
        loads.put(Flags.extractId(cpu.flags), 0f);
        for (int i = 0; i < GameConstants.TICKS_PER_SECOND; i++) waveEngine.update(1f / 60);
        loads.put(Flags.extractId(cpu.flags), 1f);
        for (int i = 0; i < GameConstants.TICKS_PER_SECOND; i++) waveEngine.update(1f / 60);
        assertEquals(1, enemySystem.waveNumber());
        assertEquals(EnemySystem.WAVE_BURSTS, enemies.size());

        // Add another Fusion Reactor (+40 -> total 90) -> hits new limit 90 -> limit becomes 130.
        var reactor2 = waveEntities.createPlayerEntity(0)
                .add(PositionComponent.tile(12, 10, PositionType.STATIC))
                .add(new StructureComponent(StructureType.FUSION_REACTOR, null, null))
                .add(HealthComponent.forStructure());
        waveEngine.addEntity(reactor2);
        loads.put(Flags.extractId(reactor2.flags), 1f);

        for (int i = 0; i < GameConstants.TICKS_PER_SECOND; i++) waveEngine.update(1f / 60);
        assertEquals(2, enemySystem.waveNumber());
        assertEquals(130f, enemySystem.emissionLimit());
        assertEquals(2, triggered.size());
        assertEquals(new GameEvent.EmissionWaveTriggered(2, 90f, 130f, 1, 1), triggered.get(1));
        assertEquals(EnemySystem.WAVE_BURSTS + 1, enemies.size());

        // Resetting restores initial threshold and wave counter.
        enemySystem.initialize(7);
        assertEquals(50f, enemySystem.emissionLimit());
        assertEquals(0, enemySystem.waveNumber());
        assertFalse(enemySystem.waveActive());
    }

    @Test
    void crossingMultipleEmissionThresholdsQueuesAllCrossedWaves() {
        var waveEngine = new Engine();
        var waveEntities = new EntityFactory();
        var waveMap = new MapSystem();
        var terrain = new WorldMapTile[20][20];
        for (var column : terrain) Arrays.fill(column, WorldMapTile.empty());
        terrain[1][1] = WorldMapTile.enemySpawner();
        waveMap.getWorldMapComponent().init(terrain, 1);

        WorkloadProvider fullLoad = new WorkloadProvider() {
            @Override public float loadOf(int structId) { return 1f; }
            @Override public void historyOf(int structId, float[] history) { Arrays.fill(history, 1f); }
        };
        var context = new LogicContextSystem();
        var enemySystem = new EnemySystem(waveEntities, waveMap, context, fullLoad, null, 50f, 40f);
        waveEngine.addSystem(context);
        waveEngine.addSystem(enemySystem);

        // 4 Fusion Reactors = 160 emission -> crosses 50, 90, 130 -> next limit 170, 3 waves queued.
        for (int i = 0; i < 4; i++) {
            waveEngine.addEntity(waveEntities.createPlayerEntity(0)
                    .add(PositionComponent.tile(10 + i, 10, PositionType.STATIC))
                    .add(new StructureComponent(StructureType.FUSION_REACTOR, null, null))
                    .add(HealthComponent.forStructure()));
        }

        for (int i = 0; i < GameConstants.TICKS_PER_SECOND; i++) waveEngine.update(1f / 60);
        assertEquals(3, enemySystem.waveNumber());
        assertEquals(170f, enemySystem.emissionLimit());
        assertEquals(3 * EnemySystem.WAVE_BURSTS - 1, enemySystem.pendingBursts());
    }

    @Test
    void firstFewWavesScaleDifficultyAcrossWavesWhileKeepingBurstCount() {
        var waveEngine = new Engine();
        var waveEntities = new EntityFactory();
        var waveMap = new MapSystem();
        var terrain = new WorldMapTile[20][20];
        for (var column : terrain) Arrays.fill(column, WorldMapTile.empty());
        for (int i = 0; i < 5; i++) terrain[1 + i * 2][1] = WorldMapTile.enemySpawner();
        waveMap.getWorldMapComponent().init(terrain, 1);

        var context = new LogicContextSystem();
        var enemySystem = new EnemySystem(waveEntities, waveMap, context);
        waveEngine.addSystem(context);
        waveEngine.addSystem(enemySystem);
        enemySystem.initialize(42);

        var enemies = waveEngine.getEntitiesFor(Family.all(EnemyComponent.class).get());

        // Wave 1: 1 spawner per burst, light drones only, 50% HP and damage.
        for (int burst = 0; burst < EnemySystem.WAVE_BURSTS; burst++) enemySystem.spawnWave(1);
        assertEquals(EnemySystem.WAVE_BURSTS, enemies.size());
        for (Entity e : enemies) {
            var type = EnemyComponent.mapper.get(e).enemyType;
            assertTrue(type == EnemyType.DRONE_1 || type == EnemyType.DRONE_2 || type == EnemyType.DRONE_3);
            assertEquals(50f, HealthComponent.mapper.get(e).maxHealth, 0.01f);
            assertEquals(50f, HealthComponent.mapper.get(e).health, 0.01f);
            assertEquals(125f, DamageComponent.mapper.get(e).maxDamage, 0.01f);
        }

        // Wave 2: 2 spawners per burst, light drones only, 65% HP and damage.
        waveEngine.removeAllEntities();
        for (int burst = 0; burst < EnemySystem.WAVE_BURSTS; burst++) enemySystem.spawnWave(2);
        assertEquals(2 * EnemySystem.WAVE_BURSTS, enemies.size());
        for (Entity e : enemies) {
            var type = EnemyComponent.mapper.get(e).enemyType;
            assertTrue(type == EnemyType.DRONE_1 || type == EnemyType.DRONE_2 || type == EnemyType.DRONE_3);
            assertEquals(65f, HealthComponent.mapper.get(e).maxHealth, 0.01f);
            assertEquals(162.5f, DamageComponent.mapper.get(e).maxDamage, 0.01f);
        }

        // Wave 3: 3 spawners per burst, introduces FOOD_BOT (no ROBOT), 80% HP and damage.
        waveEngine.removeAllEntities();
        for (int burst = 0; burst < 10; burst++) enemySystem.spawnWave(3);
        assertEquals(30, enemies.size());
        boolean sawFoodBot = false;
        for (Entity e : enemies) {
            var type = EnemyComponent.mapper.get(e).enemyType;
            assertNotEquals(EnemyType.ROBOT, type);
            if (type == EnemyType.FOOD_BOT) {
                sawFoodBot = true;
                assertEquals(400f, HealthComponent.mapper.get(e).maxHealth, 0.01f);
                assertEquals(400f, DamageComponent.mapper.get(e).maxDamage, 0.01f);
            } else {
                assertEquals(80f, HealthComponent.mapper.get(e).maxHealth, 0.01f);
                assertEquals(200f, DamageComponent.mapper.get(e).maxDamage, 0.01f);
            }
        }
        assertTrue(sawFoodBot);

        // Wave 4: 4 spawners per burst, all enemy types, 90% HP and damage.
        waveEngine.removeAllEntities();
        enemySystem.spawnWave(4);
        assertEquals(4, enemies.size());
        for (Entity e : enemies) {
            var type = EnemyComponent.mapper.get(e).enemyType;
            float baseHp = (type == EnemyType.FOOD_BOT || type == EnemyType.ROBOT) ? 500f : 100f;
            float baseDmg = (type == EnemyType.FOOD_BOT || type == EnemyType.ROBOT) ? 500f : 250f;
            assertEquals(baseHp * 0.9f, HealthComponent.mapper.get(e).maxHealth, 0.01f);
            assertEquals(baseDmg * 0.9f, DamageComponent.mapper.get(e).maxDamage, 0.01f);
        }

        // Wave 5+: full difficulty (all 5 spawners, 100% stats), and direct spawnWave() at wave 0 uses full difficulty.
        waveEngine.removeAllEntities();
        enemySystem.spawnWave(EnemySystem.FULL_DIFFICULTY_WAVE);
        assertEquals(5, enemies.size());
        for (Entity e : enemies) {
            var type = EnemyComponent.mapper.get(e).enemyType;
            float baseHp = (type == EnemyType.FOOD_BOT || type == EnemyType.ROBOT) ? 500f : 100f;
            float baseDmg = (type == EnemyType.FOOD_BOT || type == EnemyType.ROBOT) ? 500f : 250f;
            assertEquals(baseHp, HealthComponent.mapper.get(e).maxHealth, 0.01f);
            assertEquals(baseDmg, DamageComponent.mapper.get(e).maxDamage, 0.01f);
        }

        waveEngine.removeAllEntities();
        enemySystem.spawnWave(); // waveNumber == 0 -> full strength (e.g. Ascension defense)
        assertEquals(5, enemies.size());
    }

    @Test
    void emissionTriggeredEarlyWavesUseWaveNumberDifficulty() {
        var waveEngine = new Engine();
        var waveEntities = new EntityFactory();
        var waveMap = new MapSystem();
        var terrain = new WorldMapTile[20][20];
        for (var column : terrain) Arrays.fill(column, WorldMapTile.empty());
        for (int i = 0; i < 5; i++) terrain[1 + i * 2][1] = WorldMapTile.enemySpawner();
        waveMap.getWorldMapComponent().init(terrain, 1);

        WorkloadProvider fullLoad = new WorkloadProvider() {
            @Override public float loadOf(int structId) { return 1f; }
            @Override public void historyOf(int structId, float[] history) { Arrays.fill(history, 1f); }
        };
        var context = new LogicContextSystem();
        var enemySystem = new EnemySystem(waveEntities, waveMap, context, fullLoad, null, 40f, 40f);
        waveEngine.addSystem(context);
        waveEngine.addSystem(enemySystem);
        enemySystem.initialize(7);
        var enemies = waveEngine.getEntitiesFor(Family.all(EnemyComponent.class).get());

        // Trigger Wave 1 (1 reactor = 40 emission) -> 4 bursts * 1 spawner = 4 light drones at 50% stats.
        waveEngine.addEntity(waveEntities.createPlayerEntity(0)
                .add(PositionComponent.tile(10, 10, PositionType.STATIC))
                .add(new StructureComponent(StructureType.FUSION_REACTOR, null, null))
                .add(HealthComponent.forStructure()));
        for (int i = 0; i < 31 * GameConstants.TICKS_PER_SECOND; i++) waveEngine.update(1f / 60);
        assertEquals(1, enemySystem.waveNumber());
        assertFalse(enemySystem.waveActive());
        assertEquals(EnemySystem.WAVE_BURSTS, enemies.size());
        for (Entity e : enemies) {
            assertEquals(50f, HealthComponent.mapper.get(e).maxHealth, 0.01f);
            assertEquals(125f, DamageComponent.mapper.get(e).maxDamage, 0.01f);
        }

        // Trigger Wave 2 (2 reactors = 80 emission) -> + 4 bursts * 2 spawners = +8 light drones.
        waveEngine.addEntity(waveEntities.createPlayerEntity(0)
                .add(PositionComponent.tile(11, 10, PositionType.STATIC))
                .add(new StructureComponent(StructureType.FUSION_REACTOR, null, null))
                .add(HealthComponent.forStructure()));
        for (int i = 0; i < 31 * GameConstants.TICKS_PER_SECOND; i++) waveEngine.update(1f / 60);
        assertEquals(2, enemySystem.waveNumber());
        assertFalse(enemySystem.waveActive());
        assertEquals(EnemySystem.WAVE_BURSTS + 2 * EnemySystem.WAVE_BURSTS, enemies.size());
    }
}
