package com.mixfa.freq_wars.api.network;


import com.mixfa.freq_wars.api.model.NetworkPacket;

public final class PacketHandlerWrapper<T extends PacketHandler> implements PacketHandler {
    public boolean enabled = true;
    public final T packetHandler;

    public PacketHandlerWrapper(T packetHandler) {
        this.packetHandler = packetHandler;
    }

    @Override
    public PacketReceivedResult onPacketReceived(StructureControl structureControl, NetworkPacket packet, StructureControl source, long flags) {
        return packetHandler.onPacketReceived(structureControl, packet, source, flags);
    }

    @Override
    public void onTick(StructureControl structureControl) {
        packetHandler.onTick(structureControl);
    }
}