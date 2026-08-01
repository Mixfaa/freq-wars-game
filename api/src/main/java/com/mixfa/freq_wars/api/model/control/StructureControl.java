package com.mixfa.freq_wars.api.model.control;

import com.mixfa.freq_wars.api.model.Ports;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.ResourceType;
import com.mixfa.freq_wars.api.model.StructureType;
import com.mixfa.freq_wars.api.model.nsdata.NetworkStructData;

import java.util.List;
import java.util.Map;

public interface StructureControl {
    int id();

    int x();

    int y();

    Map<ResourceType, Long> resources();

    ResourceToken obtainToken(ResourceType type, long amount);

    void putToken(ResourceToken token);

    void send(NetworkPacket packet, StructureControl networkStructure, long flags);

    boolean trySendToTransmitter(NetworkPacket packet, long flags);

    void subscribeReceive(PacketReceivedHandler listener);

    void unsubscribeReceive(PacketReceivedHandler listener);

    String name();

    StructureType structureType();

    NetworkStructureLevel structureLevel();

    Ports<? extends StructureControl> ports();

    List<NetworkStructData> data();

    default <T extends NetworkStructData> T findFistDataOfClass(Class<T> clazz) {
        for (NetworkStructData datum : data())
            if (datum.getClass().equals(clazz))
                return (T) datum;

        return null;
    }

    boolean isHealthy();

    default boolean isCloudStorage() {
        return false;
    }
}