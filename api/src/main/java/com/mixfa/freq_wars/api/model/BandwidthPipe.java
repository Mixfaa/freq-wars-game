package com.mixfa.freq_wars.api.model;

import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

public interface BandwidthPipe {
    CompletableFuture<PipeTransferResult> put(ResourceToken resourceToken, int targetInventory);
    void put(ResourceToken resourceToken, int targetInventory, Consumer<PipeTransferResult> onFinish);
}
