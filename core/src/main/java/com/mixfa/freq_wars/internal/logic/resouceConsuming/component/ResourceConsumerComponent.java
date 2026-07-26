package com.mixfa.freq_wars.internal.logic.resouceConsuming.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.model.ResourceType;
import com.mixfa.freq_wars.api.model.TickClock;
import com.mixfa.freq_wars.internal.logic.inventory.StructureSystem;

import java.util.EnumMap;
import java.util.Map;

public class ResourceConsumerComponent implements Component {
    public final Entity entity;
    public final EnumMap<ResourceType, Long> resources = new EnumMap<>(ResourceType.class);
    public TickClock timer;
    public boolean isSuspended = false;
    public final StructureSystem structureSystem;

    public ResourceConsumerComponent(Entity entity, Map<ResourceType, Long> resources, TickClock timer, StructureSystem structureSystem) {
        this.entity = entity;
        this.resources.putAll(resources);
        this.timer = timer;
        this.structureSystem = structureSystem;
    }

    public static ResourceConsumerComponent withDefaultTimer(Entity ent, Map<ResourceType, Long> resources, StructureSystem structureSystem) {
        return new ResourceConsumerComponent(
                ent,
                resources,
                TickClock.of(5 * 60),
                structureSystem
        );
    }

    public boolean tryConsumeResources() {
        if (timer.update()) {
            var isSuccessful = structureSystem.tryTakeMulti(resources, entity);

            isSuspended = isSuccessful;
            return isSuccessful;
        } else return isSuspended;
    }

    public static final ComponentMapper<ResourceConsumerComponent> mapper = ComponentMapper.getFor(ResourceConsumerComponent.class);
}