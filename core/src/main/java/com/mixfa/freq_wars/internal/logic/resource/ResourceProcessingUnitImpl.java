package com.mixfa.freq_wars.internal.logic.resource;

import com.mixfa.freq_wars.api.model.ResourceConvertion;
import com.mixfa.freq_wars.api.model.control.ResourceProcessingUnit;

import com.mixfa.freq_wars.internal.logic.resource.component.ResourceProcessorComponent;


public class ResourceProcessingUnitImpl implements ResourceProcessingUnit {
    private final ResourceProcessorComponent component;

    public ResourceProcessingUnitImpl(ResourceProcessorComponent component) {
        this.component = component;
    }

    @Override
    public ResourceConvertion getConversion() {
        return component.resourceConvertion();
    }

    @Override
    public void setConversion(ResourceConvertion resourceConvertion) {
        component.setResourceConversion(resourceConvertion);
    }

    @Override
    public boolean isWorking() {
        return component.timer.isActive();
    }
}
