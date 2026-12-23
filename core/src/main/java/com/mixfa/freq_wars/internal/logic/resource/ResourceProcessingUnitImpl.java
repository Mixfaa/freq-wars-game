package com.mixfa.freq_wars.internal.logic.resource;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.enumeration.ResourceConversion;
import com.mixfa.freq_wars.api.control.processor.ResourceProcessingUnit;

import com.mixfa.freq_wars.internal.logic.controlunit.ControlUnitImpl;
import com.mixfa.freq_wars.internal.logic.resource.component.ResourceProcessorComponent;


public class ResourceProcessingUnitImpl extends ControlUnitImpl implements ResourceProcessingUnit {
    private final ResourceProcessorComponent component;

    public ResourceProcessingUnitImpl(Entity entity, ResourceProcessorComponent component) {
        super(entity);
        this.component = component;
    }

    @Override
    public ResourceConversion getConversion() {
        return component.resourceConversion();
    }

    @Override
    public void setConversion(ResourceConversion resourceConvertion) {
        component.setResourceConversion(resourceConvertion);
    }

    @Override
    public boolean isWorking() {
        return isEnabled() && component.timer.isActive();
    }
}
