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
}
