package com.mixfa.freq_wars.internal.logic.resource.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.RecoverableAction;
import com.mixfa.freq_wars.api.RecoverableGameException;
import com.mixfa.freq_wars.api.core.GameCtx;
import com.mixfa.freq_wars.api.enumeration.ProcessingModule;
import com.mixfa.freq_wars.api.enumeration.ProcessorLevel;
import com.mixfa.freq_wars.api.enumeration.ResourceConvertion;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.time.TickTimer;
import com.mixfa.freq_wars.internal.logic.core.impl.GameImpl;
import com.mixfa.freq_wars.internal.logic.resource.ResourceProcessingUnitImpl;
import lombok.Getter;
import lombok.experimental.Accessors;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Accessors(fluent = true)
public class ResourceProcessorComponent implements Component {
    @Getter
    private ResourceConvertion resourceConvertion = null;
    public final Map<ResourceType, Long> conversionInputs = new HashMap<>();
    public final Map<ResourceType, Long> conversionOutputs = new HashMap<>();
    public final TickTimer timer = TickTimer.default2secTimer();
    @Getter
    private ProcessorLevel level = ProcessorLevel.LEVEL_1;
    public ProcessingModule processingModule = ProcessingModule.BASIC_SYNTHESIS_MODULE;
    public final ResourceProcessingUnitImpl resourceProcessingUnit;

    public void setLevel(ProcessorLevel newLevel) {
        this.level = newLevel;
        if (resourceConvertion == null)
            return;

        this.conversionInputs.clear();
        this.conversionOutputs.clear();

        resourceConvertion.input().forEach((type, amount) -> conversionInputs.put(type, (long) (amount * level.ioMultiplier)));
        resourceConvertion.output().forEach((type, amount) -> conversionOutputs.put(type, (long) (amount * level.ioMultiplier)));
    }

    public void setResourceConversion(ResourceConvertion resourceConvertion) {
        if (resourceConvertion != null && resourceConvertion.requiredModule() != processingModule)
            throw new RecoverableGameException("Required module not installed", List.of(
                    new RecoverableAction("Install module", () -> {
                        ((GameImpl) GameCtx.instance()).resourceProcessingSystem().installModule(this, resourceConvertion.requiredModule());
                        this.setResourceConversion(resourceConvertion);
                    })
            ));

        this.resourceConvertion = resourceConvertion;

        this.conversionInputs.clear();
        this.conversionOutputs.clear();

        if (resourceConvertion != null) {
            timer.tickDuration(resourceConvertion.tickDuration());
            timer.reset();

            resourceConvertion.input().forEach((type, amount) -> conversionInputs.put(type, (long) (amount * level.ioMultiplier)));
            resourceConvertion.output().forEach((type, amount) -> conversionOutputs.put(type, (long) (amount * level.ioMultiplier)));
        }
    }

    public ResourceProcessorComponent(Entity entity) {
        this.resourceProcessingUnit = new ResourceProcessingUnitImpl(entity, this);
    }

    public static final ComponentMapper<ResourceProcessorComponent> mapper = ComponentMapper.getFor(ResourceProcessorComponent.class);
}