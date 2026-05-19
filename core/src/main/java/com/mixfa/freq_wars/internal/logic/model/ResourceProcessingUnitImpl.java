package com.mixfa.freq_wars.internal.logic.model;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.model.ResourceConvertion;
import com.mixfa.freq_wars.api.model.ResourceProcessingUnit;
import com.mixfa.freq_wars.internal.logic.system.ResourceProcessingSystem;
import lombok.RequiredArgsConstructor;


@RequiredArgsConstructor
public class ResourceProcessingUnitImpl implements ResourceProcessingUnit {
    private final Entity entity;
    private final ResourceProcessingSystem resourceProcessingSystem;

    @Override
    public ResourceConvertion getConvertion() {
        return resourceProcessingSystem.getConvertion(entity);
    }

    @Override
    public void setConvertion(ResourceConvertion convertion) {
        resourceProcessingSystem.setConvertion(entity, convertion);
    }
}
