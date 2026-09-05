package com.mixfa.freq_wars.api.model.control;

import com.mixfa.freq_wars.api.model.Ports;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.ResourceType;
import com.mixfa.freq_wars.api.model.StructureType;
import com.mixfa.freq_wars.api.model.nsdata.NetworkStructData;

import java.util.Map;
import java.util.Set;
import java.util.function.Function;

public interface StructureControl {
    int id();

    int x();

    int y();

    Map<ResourceType, Long> resources();

    ResourceToken obtainToken(ResourceType type, long amount);

    void putToken(ResourceToken token);

    void send(StructureControl dst, NetworkPacket packet, long flags);

    boolean trySendToTransmitter(NetworkPacket packet, long flags);

    String name();

    StructureType structureType();

    NetworkStructureLevel structureLevel();

    Ports<? extends StructureControl> ports();

    Set<NetworkStructData> data();

    PacketHandlerWrapper[] packetHandlers();

    PacketHandlerWrapper addPacketHandler(PacketHandler packetHandler);

    default <T extends NetworkStructData> T findFistDataOfClass(Class<T> clazz) {
        for (NetworkStructData datum : data())
            if (clazz.isInstance(datum))
                return (T) datum;

        return null;
    }

    default <T extends NetworkStructData> T findFirstDataOfClassOr(Class<T> clazz, T defaultValue) {
        var res = findFistDataOfClass(clazz);
        return res == null ? defaultValue : res;
    }

    default <T extends NetworkStructData> T findFirstDataOfClassOrPut(Class<T> clazz, Function<StructureControl, T> defaultValue) {
        var res = findFistDataOfClass(clazz);
        if (res == null) {
            res = defaultValue.apply(this);
            data().add(res);
        }
        return res;
    }

    default boolean containsDataOfClass(Class<? extends NetworkStructData> clazz) {
        for (NetworkStructData datum : data())
            if (clazz.isInstance(datum))
                return true;

        return false;
    }

    boolean isHealthy();

    default boolean isCloudStorage() {
        return false;
    }
}