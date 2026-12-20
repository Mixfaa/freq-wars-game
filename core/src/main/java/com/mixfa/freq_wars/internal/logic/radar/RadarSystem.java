package com.mixfa.freq_wars.internal.logic.radar;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.mixfa.freq_wars.api.control.radar.RadarEvent;
import com.mixfa.freq_wars.api.control.radar.RadarTarget;
import com.mixfa.freq_wars.api.time.TickClock;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.core.LogicIteratingSystem;
import com.mixfa.freq_wars.internal.logic.damage.component.DamageComponent;
import com.mixfa.freq_wars.internal.logic.enemy.component.EnemyComponent;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.radar.component.RadarComponent;
import com.mixfa.freq_wars.internal.logic.resouceConsuming.component.ResourceConsumerComponent;
import com.mixfa.freq_wars.internal.logic.spatial.SpatialIndex;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkModel;
import com.mixfa.freq_wars.internal.utils.Utils;

import java.util.ArrayList;

public class RadarSystem extends LogicIteratingSystem {
    private boolean isTimerTicked = false;
    private final NetworkModel networkModel;

    private record RadarTargetImpl(float posX, float posY, float distance) implements RadarTarget {
    }

    public RadarSystem(NetworkModel networkModel) {
        super(Family.all(RadarComponent.class, PositionComponent.class, ResourceConsumerComponent.class).get());
        this.networkModel = networkModel;
    }

    private static final Family enemyFamily = Family.all(
            EnemyComponent.class,
            PositionComponent.class,
            DamageComponent.class
    ).get();

    private final TickClock scanClock = TickClock.ofSeconds(0.5f);
    private final SpatialIndex targets = new SpatialIndex();

    @Override
    public void processLogic(float deltaTime) {
        isTimerTicked = scanClock.update();
        targets.clear();
        if (!isTimerTicked || getEntities().size() == 0) return;
        for (var enemy : getEngine().getEntitiesFor(enemyFamily)) {
            if (Flags.isEnemy(enemy) && HealthComponent.mapper.has(enemy)) targets.add(enemy);
        }
    }

    @Override
    public void processEntityLogic(Entity entity, float deltaTime) {
        var radarCmp = RadarComponent.mapper.get(entity);
        if (!radarCmp.controlUnit.isEnabled()) return;

        var rcc = ResourceConsumerComponent.mapper.get(entity);
        if (!rcc.tryConsumeResources()) return;

        if (!isTimerTicked) return;

        var posCmp = PositionComponent.mapper.get(entity);

        var targetsEvent = new RadarEvent.TargetsEvent(new ArrayList<>());

        int count = targets.query(posCmp.x, posCmp.y, RadarComponent.RADAR_RADIUS, true);
        for (int i = 0; i < count; i++) {
            var enemyPos = PositionComponent.mapper.get(targets.candidate(i));
            float distance = Utils.distance(posCmp, enemyPos);
            if (distance <= RadarComponent.RADAR_RADIUS)
                targetsEvent.targets.add(new RadarTargetImpl(enemyPos.x, enemyPos.y, distance));
        }

        if (targetsEvent.targets.isEmpty()) return;

        var structCmp = StructureComponent.mapper.get(entity).structControl;
        networkModel.sendInstant(structCmp, structCmp, targetsEvent, 0);
    }
}