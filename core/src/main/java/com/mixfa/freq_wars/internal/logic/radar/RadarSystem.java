package com.mixfa.freq_wars.internal.logic.radar;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.mixfa.freq_wars.api.control.radar.RadarEvent;
import com.mixfa.freq_wars.api.control.radar.RadarTarget;
import com.mixfa.freq_wars.api.time.TickClock;
import com.mixfa.freq_wars.internal.logic.core.LogicIteratingSystem;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.radar.component.RadarComponent;
import com.mixfa.freq_wars.internal.logic.resouceConsuming.component.ResourceConsumerComponent;
import com.mixfa.freq_wars.internal.logic.spatial.SpatialQuery;
import com.mixfa.freq_wars.internal.logic.spatial.WorldSpatialIndex;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.utils.Utils;

import java.util.ArrayList;

public class RadarSystem extends LogicIteratingSystem {
    private boolean isTimerTicked = false;

    private final TickClock scanClock = TickClock.ofSeconds(0.5f);
    private final WorldSpatialIndex spatial;
    private final SpatialQuery candidates = new SpatialQuery();

    private record RadarTargetImpl(float posX, float posY, float distance) implements RadarTarget {
    }

    public RadarSystem(WorldSpatialIndex spatial) {
        super(Family.all(RadarComponent.class, PositionComponent.class, ResourceConsumerComponent.class).get());
        this.spatial = spatial;
    }

    @Override
    public void processLogic(float deltaTime) {
        isTimerTicked = scanClock.update();
        if (!isTimerTicked || getEntities().size() == 0) return;
        spatial.refreshTargets();
    }

    @Override
    public void processEntityLogic(Entity entity, float deltaTime) {
        var healthCmp = HealthComponent.mapper.get(entity);
        if (healthCmp != null && !healthCmp.isWorking()) return;

        var radarCmp = RadarComponent.mapper.get(entity);
        if (!radarCmp.controlUnit.isEnabled()) return;

        var rcc = ResourceConsumerComponent.mapper.get(entity);
        if (!rcc.tryConsumeResources()) return;

        if (!isTimerTicked) return;

        var posCmp = PositionComponent.mapper.get(entity);

        var targetsEvent = new RadarEvent.TargetsEvent(new ArrayList<>());

        for (Entity enemy : spatial.enemies.query(posCmp.x, posCmp.y, RadarComponent.RADAR_RADIUS, true, candidates)) {
            if (!WorldSpatialIndex.isRadarTarget(enemy)) continue;
            var enemyPos = PositionComponent.mapper.get(enemy);
            float distance = Utils.distance(posCmp, enemyPos);
            if (distance <= RadarComponent.RADAR_RADIUS)
                targetsEvent.targets.add(new RadarTargetImpl(enemyPos.x, enemyPos.y, distance));
        }

        if (targetsEvent.targets.isEmpty()) return;

        var structCmp = StructureComponent.mapper.get(entity).structControl;
        structCmp.receive(structCmp, targetsEvent, 0);
    }
}
