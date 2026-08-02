package com.mixfa.freq_wars.internal.logic.resouceConsuming.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.model.ResourceType;
import com.mixfa.freq_wars.api.model.TickClock;
import com.mixfa.freq_wars.internal.logic.inventory.StructureSystem;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

public class ResourceConsumerComponent implements Component {
    public final Entity entity;
    public final Map<ResourceType, Long> resources = new HashMap<>();
    public TickClock clock;
    public boolean isSuspended = false;
    public final StructureSystem structureSystem;

    public ResourceConsumerComponent(Entity entity, Map<ResourceType, Long> resources, TickClock clock, StructureSystem structureSystem) {
        this.entity = entity;
        this.resources.putAll(resources);
        this.clock = clock;
        this.structureSystem = structureSystem;
    }

    public static ResourceConsumerComponent withDefaultTimer(Entity ent, Map<ResourceType, Long> resources, StructureSystem structureSystem) {
        return new ResourceConsumerComponent(
                ent,
                resources,
                TickClock.ofSeconds(5),
                structureSystem
        );
    }

    public boolean tryConsumeResources() {
        if (clock.update())
            isSuspended = structureSystem.tryTakeMulti(resources, entity);
        return isSuspended;
    }

    public static final ComponentMapper<ResourceConsumerComponent> mapper = ComponentMapper.getFor(ResourceConsumerComponent.class);
}