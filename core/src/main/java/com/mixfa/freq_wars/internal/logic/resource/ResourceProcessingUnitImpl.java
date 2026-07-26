package com.mixfa.freq_wars.internal.logic.resource;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.model.ResourceConvertion;
import com.mixfa.freq_wars.api.model.control.ResourceProcessingUnit;

import com.mixfa.freq_wars.internal.logic.resource.component.ResourceProcessorComponent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;


public class ResourceProcessingUnitImpl implements ResourceProcessingUnit {
    private final Entity entity;
    private final ResourceProcessorComponent component;
    private final ResourceProcessingSystem resourceProcessingSystem;

    public ResourceProcessingUnitImpl(Entity entity, ResourceProcessorComponent component, ResourceProcessingSystem resourceProcessingSystem) {
        this.entity = entity;
        this.component = component;
        this.resourceProcessingSystem = resourceProcessingSystem;
    }

    @Override
    public ResourceConvertion getConversion() {
        return resourceProcessingSystem.getConversion(entity);
    }

    @Override
    public void setConversion(ResourceConvertion resourceConvertion) {
        resourceProcessingSystem.setConversion(entity, resourceConvertion);
    }

    @Override
    public boolean isWorking() {
        return component.timer.isActive();
    }
}
