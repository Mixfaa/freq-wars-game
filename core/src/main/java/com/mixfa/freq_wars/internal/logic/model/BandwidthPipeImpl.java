package com.mixfa.freq_wars.internal.logic.model;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.model.BandwidthPipe;
import com.mixfa.freq_wars.api.model.PipeTransferResult;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.internal.logic.system.BandwidthSystem;

import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

public record BandwidthPipeImpl(
        BandwidthSystem bandwidthSystem,
        Entity bandwidthEntity
) implements BandwidthPipe {
    @Override
    public CompletableFuture<PipeTransferResult> put(ResourceToken resourceToken, int targetInventory) {
        var future = new CompletableFuture<PipeTransferResult>();
        bandwidthSystem.enqueueTransfer(resourceToken, targetInventory, future::complete, bandwidthEntity);

        return future;
    }

    @Override
    public void put(ResourceToken resourceToken, int targetInventory, Consumer<PipeTransferResult> onFinish) {
        bandwidthSystem.enqueueTransfer(resourceToken, targetInventory, onFinish, bandwidthEntity);
    }
}
