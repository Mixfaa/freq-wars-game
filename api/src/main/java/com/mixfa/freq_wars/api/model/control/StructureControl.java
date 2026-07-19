package com.mixfa.freq_wars.api.model.control;

import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.ResourceType;

import java.util.Map;

public interface StructureControl {
    long id();

    NetworkStructure getStructure();

    Map<ResourceType, Long> resources();

    ResourceToken obtainToken(ResourceType type, long amount);

    void putToken(ResourceToken token);

    void send(NetworkPacket packet, NetworkStructure networkStructure, long flags);

    void subscribeReceive(PacketReceivedListener listener);

    void unsubscribeReceive(PacketReceivedListener listener);
}