package com.mixfa.freq_wars.internal.logic.core.impl;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.EntityListener;
import com.badlogic.ashley.core.Family;
import com.mixfa.freq_wars.api.core.GameConstants;
import com.mixfa.freq_wars.api.core.WorkloadProvider;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.industry.PowerComponent;
import com.mixfa.freq_wars.internal.logic.mining.component.MinerComponent;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.resouceConsuming.component.ResourceConsumerComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.OutpostComponent;
import com.mixfa.freq_wars.internal.utils.Utils;
import com.badlogic.ashley.systems.IteratingSystem;
import com.mixfa.freq_wars.internal.logic.resource.component.ResourceProcessorComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.statistics.RollingMetric;
import com.mixfa.freq_wars.internal.logic.core.shared.InitializableSystem;

import java.util.HashMap;
import java.util.Map;


public class WorkloadProviderImpl extends IteratingSystem implements WorkloadProvider, EntityListener, InitializableSystem {
    private static final int HISTORY_SIZE = 10;

    private final Map<Integer, RollingMetric> structMap = new HashMap<>();
    private int tickCounter = 0;

    private static final Family family = Family.all(StructureComponent.class).get();

    public WorkloadProviderImpl() {
        super(family, 1000);
    }

    @Override
    public void addedToEngine(Engine engine) {
        engine.addEntityListener(family, this);
        super.addedToEngine(engine);
    }

    @Override public void removedFromEngine(Engine engine) {
        engine.removeEntityListener(this);
        initialize(0);
        super.removedFromEngine(engine);
    }

    @Override public void initialize(int seed) {
        tickCounter = 0;
        structMap.clear();
    }

    @Override public float loadOf(int structId) {
        var metric = structMap.get(structId);
        return metric == null ? 0 : (float) metric.latest() / GameConstants.TICKS_PER_SECOND;
    }

    @Override public void historyOf(int structId, float[] history) {
        var metric = structMap.get(structId);
        if (metric == null) java.util.Arrays.fill(history, 0);
        else metric.history(history, 1f / GameConstants.TICKS_PER_SECOND);
    }

    @Override public void update(float deltaTime) {
        super.update(deltaTime);
        if (++tickCounter < GameConstants.TICKS_PER_SECOND) return;
        tickCounter = 0;
        for (var metric : structMap.values()) metric.commit();
    }

    private static boolean active(Entity entity, StructureComponent structure) {
        if (!Utils.isControlUnitEnabled(entity)) return false;
        var health = HealthComponent.mapper.get(entity);
        if (health != null && !health.isWorking()) return false;
        var processor = ResourceProcessorComponent.mapper.get(entity);
        if (processor != null) return processor.timer.isActive();
        var consumer = ResourceConsumerComponent.mapper.get(entity);
        if (consumer != null) return consumer.isWorking;
        if (entity.getComponent(OutpostComponent.class) != null) return OutpostComponent.linked(entity);
        if (MinerComponent.mapper.has(entity)) return true;
        var generator = entity.getComponent(PowerComponent.Generator.class);
        if (generator != null && !Flags.hasFlag(entity.flags, Flags.CLOUD_STORAGE))
            return !generator.daylightOnly();
        return structure.sentThisTick || !structure.transferRequestQueue.isEmpty();
    }

    @Override
    protected void processEntity(Entity entity, float deltaTime) {
        if (!active(entity, StructureComponent.mapper.get(entity))) return;
        structMap.computeIfAbsent(Flags.extractId(entity.flags), _ -> new RollingMetric(HISTORY_SIZE)).add(1);
    }

    @Override
    public void entityAdded(Entity entity) {

    }

    @Override
    public void entityRemoved(Entity entity) {
        structMap.remove(Flags.extractId(entity.flags));
    }
}
