package com.mixfa.freq_wars.api.model;

import java.util.function.BiConsumer;

public interface BandwidthPipe {
    void put(ResourceToken resourceToken, int targetInventory, BiConsumer<ResourceToken, ResourceToken> onFinish);
}
