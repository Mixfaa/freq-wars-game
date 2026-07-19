package com.mixfa.freq_wars.api.model.control;

public interface PacketReceivedListener {
    void onPacketReceived(StructureControl structureControl, NetworkPacket packet, NetworkStructure source, long flags);
}