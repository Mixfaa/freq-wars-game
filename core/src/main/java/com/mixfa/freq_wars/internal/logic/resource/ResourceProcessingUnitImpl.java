package com.mixfa.freq_wars.internal.logic.resource;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.model.ResourceConvertion;
import com.mixfa.freq_wars.api.model.control.ResourceProcessingUnit;

import lombok.RequiredArgsConstructor;


@RequiredArgsConstructor
public class ResourceProcessingUnitImpl implements ResourceProcessingUnit {
    private final Entity entity;
    private final ResourceProcessingSystem resourceProcessingSystem;

    @Override
    public ResourceConvertion getConvertion() {
        return resourceProcessingSystem.getConversion(entity);
    }

    @Override
    public void setConvertion(ResourceConvertion convertion) {
        resourceProcessingSystem.setConversion(entity, convertion);
    }
}
