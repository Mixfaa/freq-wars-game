package com.mixfa.freq_wars.api.model.control;


public final class PacketHandlerWrapper implements PacketHandler {
    public boolean enabled = true;
    public final PacketHandler packetHandler;

    public PacketHandlerWrapper(PacketHandler packetHandler) {
        this.packetHandler = packetHandler;
    }

    @Override
    public PacketReceivedResult onPacketReceived(StructureControl structureControl, NetworkPacket packet, StructureControl source, long flags) {
        return packetHandler.onPacketReceived(structureControl, packet, source, flags);
    }
}