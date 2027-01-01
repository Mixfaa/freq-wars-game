package com.mixfa.freq_wars.internal.logic.resouceConsuming.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.enumeration.StructureType;
import com.mixfa.freq_wars.api.time.TickClock;
import com.mixfa.freq_wars.internal.utils.Utils;
import com.mixfa.freq_wars.internal.logic.structure.StructureSystem;

import java.util.HashMap;
import java.util.Map;

public class ResourceConsumerComponent implements Component {
    public final Entity entity;
    public final Map<ResourceType, Long> resources = new HashMap<>();
    public TickClock clock;
    public boolean isWorking = false;
    public final StructureSystem structureSystem;

    public ResourceConsumerComponent(Entity entity, Map<ResourceType, Long> resources, TickClock clock, StructureSystem structureSystem) {
        this.entity = entity;
        this.resources.putAll(resources);
        this.clock = clock;
        this.structureSystem = structureSystem;
    }

    public static ResourceConsumerComponent withDefault2SecTimer(Entity ent, Map<ResourceType, Long> resources, StructureSystem structureSystem) {
        return new ResourceConsumerComponent(
                ent,
                resources,
                TickClock.default2secTimer(),
                structureSystem
        );
    }

    public static final Map<StructureType, Map<ResourceType, Long>> operatingInputs = Map.of(
            StructureType.RADAR, Map.of(ResourceType.RADAR_PULSE, 1L),
            StructureType.JAMMER, Map.of(ResourceType.NOISE_BURST, 1L),
            StructureType.HEALER, Map.of(ResourceType.REPAIR_PATCH, 1L),
            StructureType.PORTABLE_JAMMER, Map.of(ResourceType.NOISE_CAPSULE, 1L)
    );

    public boolean tryConsumeResources() {
        if (!Utils.isControlUnitEnabled(entity)) {
            isWorking = false;
            return false;
        }
        if (!isWorking) {
            if (structureSystem.tryTakeMulti(resources, entity)) {
                isWorking = true;
                clock.reset();
            }
            return isWorking;
        }
        if (clock.update()) {
            isWorking = structureSystem.tryTakeMulti(resources, entity);
        }
        return isWorking;
    }

    public static final ComponentMapper<ResourceConsumerComponent> mapper = ComponentMapper.getFor(ResourceConsumerComponent.class);
}
