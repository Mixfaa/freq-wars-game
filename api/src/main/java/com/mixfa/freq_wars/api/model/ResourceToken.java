package com.mixfa.freq_wars.api.model;

import com.mixfa.freq_wars.api.model.control.NetworkPacket;

public interface ResourceToken extends Consumable, NetworkPacket {
    long id();

    ResourceType resourceType();

    long amount();

    int inventoryId();

    ResourceToken take(long amount);

    void drop(long amount);

    void put(ResourceToken resourceToken);
}