package com.mixfa.freq_wars.internal.logic.radar;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.gdx.utils.DefaultPool;
import com.badlogic.gdx.utils.Pool;
import com.mixfa.freq_wars.api.model.FrequencyFunction;
import com.mixfa.freq_wars.api.model.control.radar.RadarEvent;
import com.mixfa.freq_wars.api.model.control.radar.RadarTarget;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.core.LogicIteratingSystem;
import com.mixfa.freq_wars.internal.logic.damage.component.DamageComponent;
import com.mixfa.freq_wars.internal.logic.enemy.component.EnemyComponent;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.radar.component.RadarComponent;
import com.mixfa.freq_wars.internal.logic.resouceConsuming.component.ResourceConsumerComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkModel;
import com.mixfa.freq_wars.internal.utils.Utils;
import lombok.Getter;
import lombok.experimental.Accessors;

import java.util.ArrayList;
import java.util.function.Predicate;

public class RadarSystem extends LogicIteratingSystem {
    private boolean isTimerTicked = false;
    private final NetworkModel networkModel;

    @Getter
    @Accessors(fluent = true)
    private static final class RadarTargetImpl implements RadarTarget, Pool.Poolable {
        public int posX;
        public int posY;
        public float distance;
        public FrequencyFunction healthFreq;

        public RadarTargetImpl setup(int posX, int posY, float distance, FrequencyFunction healthFreq) {
            this.posX = posX;
            this.posY = posY;
            this.distance = distance;
            this.healthFreq = healthFreq;
            return this;
        }

        @Override
        public void reset() {

        }
    }

    private final Pool<RadarTargetImpl> radarTargetPool = new DefaultPool<>(RadarTargetImpl::new);
    private final RadarEvent.TargetsEvent targetsEvent = new RadarEvent.TargetsEvent(new ArrayList<>());

    public RadarSystem(NetworkModel networkModel) {
        super(Family.all(RadarComponent.class, PositionComponent.class, ResourceConsumerComponent.class).get());
        this.networkModel = networkModel;
    }

    private static final Family enemyFamily = Family.all(
            EnemyComponent.class,
            PositionComponent.class,
            DamageComponent.class
    ).get();

    @FunctionalInterface
    private interface EnemyHandler {
        void accept(Entity entity, float distance);
    }

    private void findEnemies(float x, float y, Predicate<Entity> filter, EnemyHandler handler) {
        getEngine().getEntitiesFor(enemyFamily)
                .forEach(entity -> {
                    if (!filter.test(entity)) return;
                    var posCmp = PositionComponent.mapper.get(entity);

                    var dist = Utils.distance(x, y, posCmp.x, posCmp.y);
                    if (dist > RadarComponent.RADAR_RADIUS) return;
                    handler.accept(entity, dist);
                });

    }

    @Override
    public void processLogic(float deltaTime) {
        isTimerTicked = RadarComponent.tickTimer.update();
    }

    @Override
    protected void processEntity(Entity entity, float deltaTime) {
        var radarCmp = RadarComponent.mapper.get(entity);
        if (!radarCmp.controlUnit.isEnabled()) return;

        var rcc = ResourceConsumerComponent.mapper.get(entity);
        if (!rcc.tryConsumeResources()) return;

        if (!isTimerTicked) return;

        var posCmp = PositionComponent.mapper.get(entity);

        findEnemies(
                posCmp.x,
                posCmp.y,
                (ent) -> Flags.isEnemy(ent) && PositionComponent.mapper.has(ent) && HealthComponent.mapper.has(ent),
                (ent, dist) -> {
                    var enemyPos = PositionComponent.mapper.get(ent);
                    var healthCmp = HealthComponent.mapper.get(ent);

                    targetsEvent.targets.add(
                            radarTargetPool.obtain().setup(
                                    enemyPos.tilePosX(),
                                    enemyPos.tilePosY(),
                                    dist,
                                    healthCmp.healthFreqFunc
                            )
                    );
                }
        );


        var structCmp = StructureComponent.mapper.get(entity);

        for (Entity port : structCmp.structControl.ports().getPorts()) {
            if (port == null) continue;

            networkModel.send(
                    structCmp.structControl,
                    StructureComponent.mapper.get(port).structControl,
                    targetsEvent,
                    0
            );
        }

        targetsEvent.targets.forEach(it -> radarTargetPool.free((RadarTargetImpl) it));
        targetsEvent.targets.clear();
    }
}