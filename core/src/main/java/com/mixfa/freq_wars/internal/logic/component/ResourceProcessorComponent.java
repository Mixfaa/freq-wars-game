package com.mixfa.freq_wars.internal.logic.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.model.ResourceConvertion;
import com.mixfa.freq_wars.internal.logic.model.ResourceProcessingUnitImpl;
import com.mixfa.freq_wars.internal.logic.system.ResourceProcessingSystem;

public class ResourceProcessorComponent implements Component {
    public ResourceConvertion convertion = null;
    public float timer = 0;
    public final ResourceProcessingUnitImpl resourceProcessingUnit;

    public ResourceProcessorComponent(Entity entity, ResourceProcessingSystem system) {
        this.resourceProcessingUnit = new ResourceProcessingUnitImpl(entity, system);
    }

    public static final ComponentMapper<ResourceProcessorComponent> mapper = ComponentMapper.getFor(ResourceProcessorComponent.class);
}
