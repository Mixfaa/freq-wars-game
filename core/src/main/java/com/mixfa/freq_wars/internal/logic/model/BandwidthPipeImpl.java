package com.mixfa.freq_wars.internal.logic.model;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.model.BandwidthPipe;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.internal.logic.system.BandwidthSystem;

import java.util.function.BiConsumer;

public record BandwidthPipeImpl(
        BandwidthSystem bandwidthSystem,
        Entity bandwidthEntity
) implements BandwidthPipe {
    @Override
    public void put(ResourceToken resourceToken, int targetInventory, BiConsumer<ResourceToken, ResourceToken> onFinish) {
        bandwidthSystem.enqueueTransfer(resourceToken, targetInventory, onFinish, bandwidthEntity);
    }
}
