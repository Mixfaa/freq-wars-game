package com.mixfa.freq_wars.api.model;

import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

public interface Inventory {
    Map<ResourceType, Long> resources();

    ResourceToken take(ResourceType type, long amount);

    void put(ResourceToken token);

    List<BiConsumer<ResourceType, Long>> onResourcesAccepted();
}
