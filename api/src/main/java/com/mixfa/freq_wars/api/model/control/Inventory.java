package com.mixfa.freq_wars.api.model.control;

import java.util.Map;

import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.ResourceType;

public interface Inventory {
    long id();

    NetworkStructure getStructure();

    Map<ResourceType, Long> resources();

    ResourceToken obtain(ResourceType type, long amount);

    void release(ResourceToken token);

    void send(ResourceToken token, NetworkStructure networkStructure, long flags);

    void subscribeReceive(ResourceTokenReceivedListener listener);
    
    void unsubscribeReceive(ResourceTokenReceivedListener listener);
}
