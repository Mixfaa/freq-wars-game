package com.mixfa.freq_wars.internal.logic.resource.component;

import com.mixfa.freq_wars.internal.logic.industry.ResearchSystem;
import com.mixfa.freq_wars.api.enumeration.Technology;
import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.*;
import com.mixfa.freq_wars.api.core.GameConstants;
import com.mixfa.freq_wars.api.impls.DefaultImpl;
import com.mixfa.freq_wars.api.network.StructureControl;
import com.mixfa.freq_wars.api.nsdata.NetworkStructData.ResourceData;
import com.mixfa.freq_wars.api.enumeration.ProcessingModule;
import com.mixfa.freq_wars.api.enumeration.ProcessorLevel;
import com.mixfa.freq_wars.api.enumeration.ResourceConversion;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.time.TickTimer;
import com.mixfa.freq_wars.internal.logic.resource.ResourceProcessingUnitImpl;
import lombok.Getter;
import lombok.experimental.Accessors;

import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.function.Consumer;

@Accessors(fluent = true)
public class ResourceProcessorComponent implements Component {
    @Getter
    private ResourceConversion resourceConversion = null;
    public final Map<ResourceType, Long> conversionInputs = new HashMap<>();
    public final Map<ResourceType, Long> conversionOutputs = new HashMap<>();
    public final TickTimer timer = TickTimer.default2secTimer();
    @Getter
    private ProcessorLevel level = ProcessorLevel.LEVEL_1;
    public ProcessingModule processingModule = ProcessingModule.BASIC_SYNTHESIS_MODULE;
    public final ResourceProcessingUnitImpl resourceProcessingUnit;

    public void setLevel(ProcessorLevel newLevel) {
        this.level = newLevel;
        if (resourceConversion == null)
            return;

        this.conversionInputs.clear();
        this.conversionOutputs.clear();

        resourceConversion.input().forEach((type, amount) -> conversionInputs.put(type, (long) (amount * level.ioMultiplier)));
        resourceConversion.output().forEach((type, amount) -> conversionOutputs.put(type, (long) (amount * level.ioMultiplier)));
        updateRates();
    }

    // Attached by the processing system when the processor enters a world, including on load.
    public transient Consumer<ProcessingModule> installer;
    public transient ResearchSystem research;

    private transient StructureControl control;

    public void bindRequests(StructureControl control) {
        this.control = control;
        if (control == null) return;
        DefaultImpl.addSupplySettings(control);
        // Preserve edited requests when loading a saved processor.
        var existing = control.findFirstDataOfClass(ResourceData.class, DefaultImpl.RECIPE_INPUTS);
        if (existing == null) {
            updateRequests();
        } else if (existing.rates().isEmpty() && !conversionInputs.isEmpty()) {
            writeRates(existing);
        }
    }

    private void writeRates(ResourceData requests) {
        requests.rates().clear();
        int duration = timer.tickDuration();
        if (duration <= 0) return;
        conversionInputs.forEach((type, amount) -> {
            if (amount > 0) {
                requests.setRate(type, amount * (double) GameConstants.TICKS_PER_SECOND / duration);
            }
        });
    }

    private void updateRates() {
        if (control == null) return;
        var requests = control.findFirstDataOfClass(ResourceData.class, DefaultImpl.RECIPE_INPUTS);
        if (requests != null) writeRates(requests);
    }

    private void updateRequests() {
        if (control == null) return;
        var requests = control.findFirstDataOfClassOrPut(ResourceData.class, DefaultImpl.RECIPE_INPUTS,
                _ -> new ResourceData("Requested inputs (reset when recipe changes)", DefaultImpl.RECIPE_INPUTS));
        requests.getResourceTypes().clear();
        requests.getResourceTypes().addAll(conversionInputs.keySet());
        writeRates(requests);
    }

    public void setResourceConversion(ResourceConversion conversion) {
        if (research != null && conversion != null) research.require(Technology.required(conversion));
        if (conversion != null && conversion.requiredModule() != processingModule)
            throw new RecoverableGameException("Required module not installed: " + conversion.requiredModule(),
                    List.of(new RecoverableAction("Install module", () -> {
                        if (installer == null) throw new GameException("Processor no longer available");
                        installer.accept(conversion.requiredModule());
                        setResourceConversion(conversion);
                    })));

        this.resourceConversion = conversion;

        this.conversionInputs.clear();
        this.conversionOutputs.clear();

        if (conversion != null) {
            timer.tickDuration(conversion.tickDuration());
            timer.reset();

            conversion.input().forEach((type, amount) -> conversionInputs.put(type, (long) (amount * level.ioMultiplier)));
            conversion.output().forEach((type, amount) -> conversionOutputs.put(type, (long) (amount * level.ioMultiplier)));
        }
        updateRequests();
    }

    public ResourceProcessorComponent(Entity entity) {
        this.resourceProcessingUnit = new ResourceProcessingUnitImpl(entity, this);
    }

    public static final ComponentMapper<ResourceProcessorComponent> mapper = ComponentMapper.getFor(ResourceProcessorComponent.class);
}
