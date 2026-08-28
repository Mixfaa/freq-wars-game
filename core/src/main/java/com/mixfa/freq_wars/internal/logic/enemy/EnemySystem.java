package com.mixfa.freq_wars.internal.logic.enemy;

import java.util.List;
import java.util.Random;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.mixfa.freq_wars.api.model.EnemyType;
import com.mixfa.freq_wars.api.model.TickClock;
import com.mixfa.freq_wars.internal.logic.core.HeatMapService;
import com.mixfa.freq_wars.internal.logic.core.LogicIteratingSystem;
import com.mixfa.freq_wars.internal.logic.damage.component.DamageComponent;
import com.mixfa.freq_wars.internal.logic.enemy.component.EnemyComponent;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.logic.LogicContextSystem;
import com.mixfa.freq_wars.internal.logic.moving.component.MovableComponent;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.rendering.AtlasManagerSystem;
import com.mixfa.freq_wars.internal.logic.structure.MapSystem;
import com.mixfa.freq_wars.internal.utils.Utils;
import com.mixfa.freq_wars.internal.utils.Vector2i;

public class EnemySystem extends LogicIteratingSystem {
    private final AtlasManagerSystem atlasManagerSystem;
    private final MapSystem mapSystem;
    private final HeatMapService heatMapService;

    private final Random random = new Random(System.currentTimeMillis());
    private final TickClock spawnTimer = TickClock.ofSeconds(260);//TickClock.ofSeconds(260);
    private final TickClock spawnTimer2 = TickClock.ofSeconds(2);
    private final EnemyFactory enemyFactory = new SimpleEnemyFactory();
    private final LogicContextSystem logicContextSystem;

    public EnemySystem(AtlasManagerSystem atlasManagerSystem, MapSystem mapSystem, HeatMapService heatMapService,
                       LogicContextSystem logicContextSystem) {
        var family = Family.all(EnemyComponent.class,
                PositionComponent.class,
                MovableComponent.class,
                DamageComponent.class,
                HealthComponent.class).get();
        super(family);
        this.atlasManagerSystem = atlasManagerSystem;
        this.mapSystem = mapSystem;
        this.heatMapService = heatMapService;
        this.logicContextSystem = logicContextSystem;
    }

    private void createEnemy(
            EnemyType enemyType,
            int x, int y) {
        var gameCoords = Utils.tileToGamePos(x, y);
        var ent = enemyFactory.createEnemyEntity(enemyType, gameCoords.x, gameCoords.y, atlasManagerSystem);
        getEngine().addEntity(ent);
    }

    private static final EnemyType[] ENEMY_TYPES = EnemyType.values();
    private int enemiesToSpawn = 0;

    @Override
    public void processLogic(float delta) {
        if (spawnTimer.update())
            enemiesToSpawn = 4;

        if (enemiesToSpawn <= 0 || spawnTimer2.update())
            return;

        --enemiesToSpawn;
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
        var healthComp = HealthComponent.mapper.get(entity);

        if (healthComp.health == 0) {
            getEngine().removeEntity(entity);
            return;
        }

        var enemyComp = EnemyComponent.mapper.get(entity);
        var movableComp = MovableComponent.mapper.get(entity);

        if (enemyComp.logicTimer.update(deltaTime) > 0 || !movableComp.hasTarget()) {
            var posComp = PositionComponent.mapper.get(entity);
            var poi = enemyComp.enemyLogic.pointOfInterest(posComp.x, posComp.y, logicContextSystem.getLogicContext());
            movableComp.setTarget(
                    Utils.tileToGamePosX(poi.x()),
                    Utils.tileToGamePosY(poi.y()));

            if (!movableComp.isFlying)
                movableComp.setTargetHeatMap(heatMapService.heatMap(List.of(poi)));
        }
    }
}