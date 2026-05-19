package com.mixfa.freq_wars.api.model;

public interface ResourceToken extends Consumable {
    ResourceType resourceType();
    long amount();
    int inventoryId();

    ResourceToken take(long amount);
    void put(ResourceToken resourceToken);
}
