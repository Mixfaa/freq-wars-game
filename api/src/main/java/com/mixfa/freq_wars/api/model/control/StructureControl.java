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

    boolean trySendToTransmitter(NetworkPacket packet, long flags);

    void subscribeReceive(PacketReceivedHandler listener);

    void unsubscribeReceive(PacketReceivedHandler listener);
}