package com.mixfa.freq_wars.api.network;

import com.mixfa.freq_wars.api.control.Ports;
import com.mixfa.freq_wars.api.model.NetworkPacket;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.enumeration.StructureType;
import com.mixfa.freq_wars.api.nsdata.NetworkStructData;

import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;

public interface StructureControl {
    int id();

    int x();

    int y();

    Map<ResourceType, Long> resources();

    default long freeInventorySpace() {
        return Long.MAX_VALUE;
    }

    /** Amount of {@code type} currently queued in transit to this structure. */
    default long incomingAmount(ResourceType type) {
        return 0;
    }

    /** Total amount of all resources currently queued in transit to this structure. */
    default long totalIncomingAmount() {
        return 0;
    }

    ResourceToken obtainToken(ResourceType type, long amount);

    void putToken(ResourceToken token);

    default void putTokenIfPossible(ResourceToken token) {
        if (token.consumed()) return;

        putToken(token);
    }

    void queueSend(StructureControl dst, NetworkPacket packet, long flags);

    boolean trySendToTransmitter(NetworkPacket packet, long flags);

    String name();

    StructureType structureType();

    NetworkStructureLevel structureLevel();

    Ports<? extends StructureControl> ports();

    Set<NetworkStructData> data();

    PacketHandlerWrapper<?>[] packetHandlers();

    <T extends PacketHandler> PacketHandlerWrapper<T> addPacketHandler(T packetHandler);

    default <T extends NetworkStructData> T findFirstDataOfClass(Class<T> clazz, Predicate<T> filter) {
        for (var datum : data())
            if (clazz.isInstance(datum) && filter.test((T) datum))
                return (T) datum;

        return null;
    }

    default <T extends NetworkStructData> T findFirstDataOfClass(Class<T> clazz) {
        return findFirstDataOfClass(clazz, _ -> true);
    }

    default <T extends NetworkStructData> T findFirstDataOfClassOr(Class<T> clazz, T defaultValue) {
        return findFirstDataOfClassOr(clazz, null, defaultValue);
    }

    default <T extends NetworkStructData> T findFirstDataOfClassOrPut(Class<T> clazz, Function<StructureControl, T> defaultValue) {
        return findFirstDataOfClassOrPut(clazz, null, defaultValue);
    }

    /**
     * Core functions with tag parameter
     */

    default <T extends NetworkStructData> T findFirstDataOfClass(Class<T> clazz, String tag) {
        return tag == null ?
                findFirstDataOfClass(clazz, _ -> true) :
                findFirstDataOfClass(clazz, data -> tag.equals(data.tag()));
    }

    default <T extends NetworkStructData> T findFirstDataOfClassOr(Class<T> clazz, String tag, T defaultValue) {
        var res = this.findFirstDataOfClass(clazz, tag);
        return res == null ? defaultValue : res;
    }

    default <T extends NetworkStructData> T findFirstDataOfClassOrPut(Class<T> clazz, String tag, Function<StructureControl, T> defaultValue) {
        var res = findFirstDataOfClass(clazz, tag);
        if (res == null) {
            res = defaultValue.apply(this);
            data().add(res);
        }
        return res;
    }

    boolean isHealthy();

    default boolean isEnabled() {
        return true;
    }

    default boolean isCloudStorage() {
        return structureType() == StructureType.CLOUD_STORAGE;
    }
}
