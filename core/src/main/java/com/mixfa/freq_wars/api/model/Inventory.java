package com.mixfa.freq_wars.api.model;

import java.util.Map;

public interface Inventory {
    Map<ResourceType, Long> resources();

    ResourceToken take(ResourceType type, long amount);

    void put(ResourceToken token);
}
