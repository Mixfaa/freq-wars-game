package com.mixfa.freq_wars.api.model.control;

public interface PacketReceivedHandler {
    PacketReceivedResult onPacketReceived(StructureControl structureControl, NetworkPacket packet, NetworkStructure source, long flags);
}