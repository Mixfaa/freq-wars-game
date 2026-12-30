package com.mixfa.freq_wars.internal.logic.structure;

import com.mixfa.freq_wars.api.network.PacketHandler;
import com.mixfa.freq_wars.api.network.PacketHandlerWrapper;
import com.mixfa.freq_wars.api.nsdata.NetworkStructData;
import com.mixfa.freq_wars.internal.logic.core.impl.PortsImpl;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.*;


@Accessors(fluent = true)
@Getter
@Setter
public class StructureSettings {
    private final Set<NetworkStructData> data = new LinkedHashSet<>();
    private PacketHandlerWrapper<?>[] packetHandlers = new  PacketHandlerWrapper<?>[0];
    private int flags = 0;
    private boolean isLinked = false;

    public <T extends PacketHandler> PacketHandlerWrapper<T> addPacketHandler(T packetHandler) {
        var wrapper = new PacketHandlerWrapper<>(packetHandler);

        var copy = new PacketHandlerWrapper[packetHandlers.length + 1];
        System.arraycopy(packetHandlers, 0, copy, 0, packetHandlers.length);
        copy[packetHandlers.length] = wrapper;

        this.packetHandlers = copy;
        return wrapper;
    }

    public StructureSettings copyFor(int structId) {
        var copy = new StructureSettings();
        copy.flags = this.flags;
        copy.isLinked = false;
        copy.packetHandlers = new PacketHandlerWrapper<?>[this.packetHandlers.length];
        for (int i = 0; i < this.packetHandlers.length; i++) {
            var src = this.packetHandlers[i];
            var cloned = new PacketHandlerWrapper<>(src.packetHandler);
            cloned.enabled = src.enabled;
            copy.packetHandlers[i] = cloned;
        }
        for (var item : this.data) {
            copy.data.add(cloneData(item, structId));
        }
        return copy;
    }

    private static NetworkStructData cloneData(NetworkStructData item, int structId) {
        return switch (item) {
            case NetworkStructData.NumberData d -> {
                var dst = new NetworkStructData.NumberData(d.name(), d.tag());
                d.copyTo(dst);
                yield dst;
            }
            case NetworkStructData.BooleanData d -> {
                var dst = new NetworkStructData.BooleanData(d.name(), d.tag());
                d.copyTo(dst);
                yield dst;
            }
            case NetworkStructData.StringData d -> {
                var dst = new NetworkStructData.StringData(d.name(), d.tag());
                d.copyTo(dst);
                yield dst;
            }
            case NetworkStructData.ResourceData d -> {
                var dst = new NetworkStructData.ResourceData(d.name(), d.tag());
                d.copyTo(dst);
                yield dst;
            }
            case NetworkStructData.ConnectionSelectData d -> {
                var dst = new NetworkStructData.ConnectionSelectData(d.name(), d.tag());
                d.copyTo(dst);
                yield dst;
            }
            case NetworkStructData.BalancingData d -> {
                var dst = new NetworkStructData.BalancingData(d.name(), d.tag(), structId);
                d.copyTo(dst);
                yield dst;
            }
            case NetworkStructData.RoutingData d -> {
                var dst = new NetworkStructData.RoutingData(d.name(), d.tag());
                d.copyTo(dst);
                yield dst;
            }
            case NetworkStructData.ChannelData d -> {
                var dst = new NetworkStructData.ChannelData(d.name(), d.tag());
                d.copyTo(dst);
                yield dst;
            }
            case NetworkStructData.WorkloadData d -> new NetworkStructData.WorkloadData(d.name(), structId);
            default -> item;
        };
    }
}
