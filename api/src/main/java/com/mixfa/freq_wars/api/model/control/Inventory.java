package com.mixfa.freq_wars.api.model.control;

import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.ResourceType;
import com.mixfa.freq_wars.api.model.Structure;
import org.apache.commons.lang3.function.TriConsumer;

import java.util.Map;

public interface Inventory {
    Map<ResourceType, Long> resources();

    ResourceToken obtain(ResourceType type, long amount);

    void release(ResourceToken token);

    void sendToNearestTransmitter(ResourceType type, long amount, long flags);

    void subscribeOnResourceAdded(TriConsumer<Inventory, ResourceType, Long> consumer);

    void unsubscribeOnResourceAdded(TriConsumer<Inventory, ResourceType, Long> consumer);

    void setInstantTransfer(ResourceType type, Structure structure);

    void clearInstantTransfer(ResourceType type);

    void clearInstantTransfers();
}
