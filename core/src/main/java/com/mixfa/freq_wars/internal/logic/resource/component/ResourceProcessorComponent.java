package com.mixfa.freq_wars.internal.logic.resource.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.model.ProcessorLevel;
import com.mixfa.freq_wars.api.model.ResourceConvertion;
import com.mixfa.freq_wars.api.model.ResourceType;
import com.mixfa.freq_wars.api.model.TickTimer;
import com.mixfa.freq_wars.internal.logic.resource.ResourceProcessingSystem;
import com.mixfa.freq_wars.internal.logic.resource.ResourceProcessingUnitImpl;
import lombok.Getter;
import lombok.experimental.Accessors;

import java.util.HashMap;
import java.util.Map;

@Accessors(fluent = true)
public class ResourceProcessorComponent implements Component {
    @Getter
    private ResourceConvertion resourceConvertion = null;
    public final Map<ResourceType, Long> conversionInputs = new HashMap<>();
    public final Map<ResourceType, Long> conversionOutputs = new HashMap<>();
    public final TickTimer timer = TickTimer.defaultTimer();
    @Getter
    private ProcessorLevel level = ProcessorLevel.LEVEL_1;
    public final ResourceProcessingUnitImpl resourceProcessingUnit;

    public void setLevel(ProcessorLevel newLevel) {
        this.level = newLevel;
        if (resourceConvertion == null)
            return;

        this.conversionInputs.clear();
        this.conversionOutputs.clear();

        resourceConvertion.input().forEach((type, amount) -> conversionInputs.put(type, (long) (amount * level.ioMultipler)));
        resourceConvertion.output().forEach((type, amount) -> conversionOutputs.put(type, (long) (amount * level.ioMultipler)));
    }

    public void setResourceConvertion(ResourceConvertion resourceConvertion) {
        this.resourceConvertion = resourceConvertion;

        this.conversionInputs.clear();
        this.conversionOutputs.clear();

        resourceConvertion.input().forEach((type, amount) -> conversionInputs.put(type, (long) (amount * level.ioMultipler)));
        resourceConvertion.output().forEach((type, amount) -> conversionOutputs.put(type, (long) (amount * level.ioMultipler)));
    }


    public ResourceProcessorComponent(Entity entity, ResourceProcessingSystem system) {
        this.resourceProcessingUnit = new ResourceProcessingUnitImpl(entity, system);
    }

    public static final ComponentMapper<ResourceProcessorComponent> mapper = ComponentMapper.getFor(ResourceProcessorComponent.class);
}
