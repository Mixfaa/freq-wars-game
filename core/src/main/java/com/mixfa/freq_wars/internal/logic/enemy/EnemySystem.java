package com.mixfa.freq_wars.internal.logic.enemy;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.utils.ImmutableArray;
import com.mixfa.freq_wars.api.core.GameConstants;
import com.mixfa.freq_wars.api.core.WorkloadProvider;
import com.mixfa.freq_wars.api.enumeration.EnemyType;
import com.mixfa.freq_wars.api.time.TickClock;
import com.mixfa.freq_wars.internal.logic.core.EntityFactory;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.core.LogicIteratingSystem;
import com.mixfa.freq_wars.internal.logic.core.impl.WorkloadProviderImpl;
import com.mixfa.freq_wars.internal.logic.core.shared.InitializableSystem;
import com.mixfa.freq_wars.internal.logic.damage.component.DamageComponent;
import com.mixfa.freq_wars.internal.logic.enemy.component.EnemyComponent;
import com.mixfa.freq_wars.internal.logic.events.GameEvent;
import com.mixfa.freq_wars.internal.logic.events.GameEvents;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.logic.LogicContextSystem;
import com.mixfa.freq_wars.internal.logic.map.MapSystem;
import com.mixfa.freq_wars.internal.logic.moving.component.MovableComponent;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.visibility.NetworkEmission;
import com.mixfa.freq_wars.internal.utils.Utils;
import com.mixfa.freq_wars.internal.utils.Vector2i;

import java.util.Random;

public class EnemySystem extends LogicIteratingSystem implements InitializableSystem {
    public static final float INITIAL_EMISSION_LIMIT = 150f;
    public static final float EMISSION_LIMIT_STEP = 75f;
    public static final int WAVE_BURSTS = 4;
    public static final int FULL_DIFFICULTY_WAVE = 5;

    private static final int DECISION_INTERVAL = GameConstants.TICKS_PER_SECOND / 2;
    private static final Family STRUCTURES = Family.all(StructureComponent.class).get();
    private static final EnemyType[] LIGHT_ENEMIES = {EnemyType.DRONE_1, EnemyType.DRONE_2, EnemyType.DRONE_3};
    private static final EnemyType[] MID_ENEMIES = {
        EnemyType.DRONE_1, EnemyType.DRONE_2, EnemyType.DRONE_3, EnemyType.FOOD_BOT
    };
    private static final EnemyType[] ALL_ENEMIES = EnemyType.values();

    public record WaveProfile(int maxSpawners, EnemyType[] enemyPool, float healthScale, float damageScale) {
    }

    public static WaveProfile profileForWave(int wave) {
        return switch (wave) {
            case 1 -> new WaveProfile(1, LIGHT_ENEMIES, 0.50f, 0.50f);
            case 2 -> new WaveProfile(2, LIGHT_ENEMIES, 0.65f, 0.65f);
            case 3 -> new WaveProfile(3, MID_ENEMIES, 0.80f, 0.80f);
            case 4 -> new WaveProfile(4, ALL_ENEMIES, 0.90f, 0.90f);
            default -> new WaveProfile(4, ALL_ENEMIES, 1.0f, 1.0f);
        };
    }

    public record WaveState(float emissionLimit, int waveNumber, int pendingBursts) {
        public WaveState {
            if (!Float.isFinite(emissionLimit) || emissionLimit <= 0f || waveNumber < 0 || pendingBursts < 0)
                throw new IllegalArgumentException("Invalid enemy wave state");
        }
    }

    private final MapSystem mapSystem;
    private final EnemyFactory enemyFactory;
    private final LogicContextSystem logicContextSystem;
    private final WorkloadProvider workloadProvider;
    private final GameEvents events;
    private final float initialEmissionLimit;
    private final float emissionLimitStep;

    private int decisionSlot;
    private final Random random = new Random();
    private final TickClock emissionCheckTimer = TickClock.ofSeconds(1);
    private final TickClock burstTimer = TickClock.ofSeconds(10);
    private ImmutableArray<Entity> structures;

    private float currentEmission = 0f;
    private float emissionLimit;
    private int waveNumber = 0;
    private int enemiesToSpawn = 0;
    private Vector2i lastFirstSpawner;

    public EnemySystem(EntityFactory entities, MapSystem mapSystem,
                       LogicContextSystem logicContextSystem) {
        this(entities, mapSystem, logicContextSystem, null, null, INITIAL_EMISSION_LIMIT, EMISSION_LIMIT_STEP);
    }

    public EnemySystem(EntityFactory entities, MapSystem mapSystem,
                       LogicContextSystem logicContextSystem,
                       WorkloadProvider workloadProvider, GameEvents events) {
        this(entities, mapSystem, logicContextSystem, workloadProvider, events, INITIAL_EMISSION_LIMIT, EMISSION_LIMIT_STEP);
    }

    public EnemySystem(EntityFactory entities, MapSystem mapSystem,
                       LogicContextSystem logicContextSystem,
                       WorkloadProvider workloadProvider, GameEvents events,
                       float initialEmissionLimit, float emissionLimitStep) {
        if (!Float.isFinite(initialEmissionLimit) || initialEmissionLimit <= 0f)
            throw new IllegalArgumentException("Initial emission limit must be positive");
        if (!Float.isFinite(emissionLimitStep) || emissionLimitStep <= 0f)
            throw new IllegalArgumentException("Emission limit step must be positive");
        var family = Family.all(
            EnemyComponent.class,
            PositionComponent.class,
            MovableComponent.class,
            DamageComponent.class,
            HealthComponent.class).get();
        super(family);
        this.enemyFactory = new PrototypingEnemyFactory(entities);
        this.mapSystem = mapSystem;
        this.logicContextSystem = logicContextSystem;
        this.workloadProvider = workloadProvider;
        this.events = events;
        this.initialEmissionLimit = initialEmissionLimit;
        this.emissionLimitStep = emissionLimitStep;
        this.emissionLimit = initialEmissionLimit;
    }

    @Override
    public void addedToEngine(Engine engine) {
        super.addedToEngine(engine);
        structures = engine.getEntitiesFor(STRUCTURES);
    }

    @Override
    public void removedFromEngine(Engine engine) {
        structures = null;
        super.removedFromEngine(engine);
    }

    @Override
    public void initialize(int seed) {
        random.setSeed(seed);
        emissionCheckTimer.reset();
        burstTimer.reset();
        currentEmission = 0f;
        emissionLimit = initialEmissionLimit;
        waveNumber = 0;
        enemiesToSpawn = 0;
        decisionSlot = 0;
        lastFirstSpawner = null;
    }

    public float currentEmission() {
        return currentEmission;
    }

    public float emissionLimit() {
        return emissionLimit;
    }

    public float emissionLimitStep() {
        return emissionLimitStep;
    }

    public int waveNumber() {
        return waveNumber;
    }

    public int pendingBursts() {
        return enemiesToSpawn;
    }

    public boolean waveActive() {
        return enemiesToSpawn > 0;
    }

    public WaveState waveState() {
        return new WaveState(emissionLimit, waveNumber, enemiesToSpawn);
    }

    public void restore(WaveState state) {
        emissionLimit = state.emissionLimit();
        waveNumber = state.waveNumber();
        enemiesToSpawn = state.pendingBursts();
        emissionCheckTimer.reset();
        burstTimer.reset();
        currentEmission = NetworkEmission.calculateTotalEmission(structures, resolveWorkloadProvider());
    }

    private WorkloadProvider resolveWorkloadProvider() {
        if (workloadProvider != null) return workloadProvider;
        var engine = getEngine();
        return engine == null ? null : engine.getSystem(WorkloadProviderImpl.class);
    }

    private void createEnemy(EnemyType enemyType, int x, int y, float healthScale, float damageScale) {
        var gameCoords = Utils.tileToGamePos(x, y);
        var ent = enemyFactory.createEnemyEntity(enemyType, gameCoords.x, gameCoords.y);
        if (healthScale != 1f) {
            var health = HealthComponent.mapper.get(ent);
            health.maxHealth *= healthScale;
            health.health *= healthScale;
        }
        if (damageScale != 1f) {
            var damage = DamageComponent.mapper.get(ent);
            damage.maxDamage *= damageScale;
        }
        getEngine().addEntity(ent);
    }

    private void spawnFrom(Vector2i spawner, WaveProfile profile) {
        var pool = profile.enemyPool();
        createEnemy(
            pool[random.nextInt(pool.length)],
            spawner.x(),
            spawner.y(),
            profile.healthScale(),
            profile.damageScale()
        );
    }

    private void publishWaveTriggered() {
        if (events == null) return;
        var spawner = lastFirstSpawner;
        if (spawner == null) {
            var spawners = mapSystem.getWorldMapComponent().spawners;
            if (spawners != null && spawners.length > 0) spawner = spawners[0];
        }
        if (spawner != null) {
            events.publish(new GameEvent.EmissionWaveTriggered(
                waveNumber, currentEmission, emissionLimit, spawner.x(), spawner.y()));
        } else {
            events.publish(new GameEvent.EmissionWaveTriggered(waveNumber, currentEmission, emissionLimit));
        }
    }

    @Override
    public void processLogic(float delta) {
        decisionSlot = (decisionSlot + 1) % DECISION_INTERVAL;

        boolean wasSpawning = enemiesToSpawn > 0;
        boolean triggered = false;
        if (emissionCheckTimer.update()) {
            currentEmission = NetworkEmission.calculateTotalEmission(structures, resolveWorkloadProvider());
            while (currentEmission >= emissionLimit) {
                emissionLimit += emissionLimitStep;
                waveNumber++;
                enemiesToSpawn += WAVE_BURSTS;
                triggered = true;
            }
        }

        if (enemiesToSpawn <= 0) {
            if (triggered) publishWaveTriggered();
            return;
        }

        if (triggered && !wasSpawning) {
            burstTimer.reset();
            --enemiesToSpawn;
            lastFirstSpawner = null;
            spawnWave();
            publishWaveTriggered();
            return;
        }

        if (triggered) publishWaveTriggered();

        if (!burstTimer.update()) return;

        --enemiesToSpawn;
        spawnWave();
    }

    public void spawnWave() {
        spawnWave(waveNumber > 0 ? waveNumber : FULL_DIFFICULTY_WAVE);
    }

    public void spawnWave(int wave) {
        var spawners = mapSystem.getWorldMapComponent().spawners;
        if (spawners == null || spawners.length == 0) {
            lastFirstSpawner = null;
            return;
        }

        var profile = profileForWave(wave);
        int activeSpawners = Math.min(spawners.length, profile.maxSpawners());
        if (activeSpawners >= spawners.length) {
            lastFirstSpawner = spawners[0];
            for (Vector2i spawner : spawners) {
                spawnFrom(spawner, profile);
            }
            return;
        }

        int[] indices = new int[spawners.length];
        for (int i = 0; i < indices.length; i++) indices[i] = i;
        for (int i = 0; i < activeSpawners; i++) {
            int j = i + random.nextInt(indices.length - i);
            int chosen = indices[j];
            indices[j] = indices[i];
            if (i == 0) lastFirstSpawner = spawners[chosen];
            spawnFrom(spawners[chosen], profile);
        }
    }

    @Override
    public void processEntityLogic(Entity entity, float deltaTime) {
        var enemy = EnemyComponent.mapper.get(entity);
        if (HealthComponent.mapper.get(entity).health <= 0) {
            enemy.state = EnemyComponent.State.DEAD;
            getEngine().removeEntity(entity);
            return;
        }

        var motion = MovableComponent.mapper.get(entity);
        var position = PositionComponent.mapper.get(entity);
        var grid = mapSystem.getWorldMapComponent().navigation();
        boolean lostTarget = enemy.target != null && !enemy.target.isHealthy();
        boolean newTerrain = !motion.isFlying && motion.terrain != grid;
        boolean scheduled = Flags.extractId(entity.flags) % DECISION_INTERVAL == decisionSlot;

        boolean needsRoute = newTerrain || motion.state == MovableComponent.State.IDLE
            || motion.state == MovableComponent.State.STUCK;
        if (scheduled || lostTarget || needsRoute) {
            var target = enemy.enemyLogic.selectTarget(position, motion.isFlying, grid,
                logicContextSystem.getLogicContext(), enemy.target);
            if (target != enemy.target || needsRoute) {
                enemy.target = target;
                if (target == null) {
                    motion.arrivalRadius = 0;
                    var world = mapSystem.getWorldMap();
                    motion.setTarget(Utils.tileToGamePosX(world.length / 2),
                        Utils.tileToGamePosY(world.length == 0 ? 0 : world[0].length / 2));
                } else {
                    // Keep some standoff inside the existing continuous damage radius.
                    motion.arrivalRadius = Math.min(GameConstants.TILE_WIDTH, DamageComponent.mapper.get(entity).maxRadius / 3);
                    motion.setTarget(target.x, target.y);
                }
            }
        }

        if (enemy.target == null) enemy.state = EnemyComponent.State.SEARCHING;
        else if (motion.state == MovableComponent.State.ARRIVED) enemy.state = EnemyComponent.State.ATTACKING;
        else enemy.state = EnemyComponent.State.APPROACHING;
    }
}
