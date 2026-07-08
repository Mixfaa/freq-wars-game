package com.mixfa.freq_wars.internal.logic.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.model.ProcessorLevel;
import com.mixfa.freq_wars.api.model.ResourceConvertion;
import com.mixfa.freq_wars.api.model.ResourceType;
import com.mixfa.freq_wars.api.model.Timer;
import com.mixfa.freq_wars.internal.logic.model.ResourceProcessingUnitImpl;
import com.mixfa.freq_wars.internal.logic.system.ResourceProcessingSystem;
import lombok.Getter;
import lombok.experimental.Accessors;

import java.util.HashMap;
import java.util.Map;

@Accessors(fluent = true)
public class ResourceProcessorComponent implements Component {
    @Getter
    private ResourceConvertion resourceConvertion = null;
    public final Map<ResourceType, Long> inputs = new HashMap<>();
    public final Map<ResourceType, Long> outputs = new HashMap<>();
    public final Timer timer = Timer.defaultDurationTimer();
    @Getter
    private ProcessorLevel level = ProcessorLevel.LEVEL_1;
    public final ResourceProcessingUnitImpl resourceProcessingUnit;

    public void setLevel(ProcessorLevel newLevel) {
        this.level = newLevel;
        if (resourceConvertion == null)
            return;

        this.inputs.clear();
        this.outputs.clear();

        resourceConvertion.input().forEach((type, amount) -> inputs.put(type, (long)(amount * level.ioMultipler)));
        resourceConvertion.output().forEach((type, amount) -> outputs.put(type, (long)(amount * level.ioMultipler)));
    }

    public void setResourceConvertion(ResourceConvertion resourceConvertion) {
        this.resourceConvertion = resourceConvertion;

        this.inputs.clear();
        this.outputs.clear();

        resourceConvertion.input().forEach((type, amount) -> inputs.put(type, (long)(amount * level.ioMultipler)));
        resourceConvertion.output().forEach((type, amount) -> outputs.put(type, (long)(amount * level.ioMultipler)));
    }


    public ResourceProcessorComponent(Entity entity, ResourceProcessingSystem system) {
        this.resourceProcessingUnit = new ResourceProcessingUnitImpl(entity, system);
    }

    public static final ComponentMapper<ResourceProcessorComponent> mapper = ComponentMapper.getFor(ResourceProcessorComponent.class);
}
