package com.mixfa.freq_wars.api.model.control;

public interface PacketHandler {
    PacketReceivedResult onPacketReceived(StructureControl structureControl, NetworkPacket packet, StructureControl source, long flags);
}