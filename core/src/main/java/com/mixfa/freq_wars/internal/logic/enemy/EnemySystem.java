package com.mixfa.freq_wars.internal.logic.enemy;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.mixfa.freq_wars.api.core.GameConstants;
import com.mixfa.freq_wars.api.enumeration.EnemyType;
import com.mixfa.freq_wars.api.time.TickClock;
import com.mixfa.freq_wars.internal.logic.core.EntityFactory;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.core.LogicIteratingSystem;
import com.mixfa.freq_wars.internal.logic.core.shared.InitializableSystem;
import com.mixfa.freq_wars.internal.logic.damage.component.DamageComponent;
import com.mixfa.freq_wars.internal.logic.enemy.component.EnemyComponent;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.logic.LogicContextSystem;
import com.mixfa.freq_wars.internal.logic.moving.component.MovableComponent;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.map.MapSystem;
import com.mixfa.freq_wars.internal.utils.Utils;
import com.mixfa.freq_wars.internal.utils.Vector2i;

import java.util.Random;

public class EnemySystem extends LogicIteratingSystem implements InitializableSystem {
    private static final int DECISION_INTERVAL = GameConstants.TICKS_PER_SECOND / 2;
    private final MapSystem mapSystem;
    private int decisionSlot;

    private final Random random = new Random();
    private final TickClock spawnTimer = TickClock.ofSeconds(666);
    private final TickClock spawnTimer2 = TickClock.ofSeconds(10);
    private final EnemyFactory enemyFactory;
    private final LogicContextSystem logicContextSystem;

    @Override
    public void initialize(int seed) {
        random.setSeed(seed);
        spawnTimer.reset();
        spawnTimer2.reset();
        enemiesToSpawn = 0;
        decisionSlot = 0;
    }

    public EnemySystem(EntityFactory entities, MapSystem mapSystem,
                       LogicContextSystem logicContextSystem) {
        var family = Family.all(
                EnemyComponent.class,
                PositionComponent.class,
                MovableComponent.class,
                DamageComponent.class,
                HealthComponent.class).get();
        super(family);
        enemyFactory = new PrototypingEnemyFactory(entities);
        this.mapSystem = mapSystem;
        this.logicContextSystem = logicContextSystem;
    }

    private void createEnemy(EnemyType enemyType, int x, int y) {
        var gameCoords = Utils.tileToGamePos(x, y);
        var ent = enemyFactory.createEnemyEntity(enemyType, gameCoords.x, gameCoords.y);
        getEngine().addEntity(ent);
    }

    private static final EnemyType[] ENEMY_TYPES = EnemyType.values();
    private int enemiesToSpawn = 0;

    @Override
    public void processLogic(float delta) {
        decisionSlot = (decisionSlot + 1) % DECISION_INTERVAL;
        if (spawnTimer.update())
            enemiesToSpawn = 4;

        if (enemiesToSpawn <= 0 || !spawnTimer2.update())
            return;

        --enemiesToSpawn;
        spawnWave();
    }

    public void spawnWave() {
        for (Vector2i spawner : mapSystem.getWorldMapComponent().spawners) {
            createEnemy(
                    ENEMY_TYPES[random.nextInt(ENEMY_TYPES.length)],
                    spawner.x(),
                    spawner.y()
            );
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
