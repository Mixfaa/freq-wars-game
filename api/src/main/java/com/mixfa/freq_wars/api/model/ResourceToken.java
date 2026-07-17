package com.mixfa.freq_wars.api.model;

public interface ResourceToken extends Consumable {
    long id();

    ResourceType resourceType();

    long amount();

    int inventoryId();

    ResourceToken take(long amount);

    void put(ResourceToken resourceToken);
}
