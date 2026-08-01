package com.mixfa.freq_wars.api.model.control;

import com.mixfa.freq_wars.api.model.Structure;

public interface PacketReceivedHandler {
    PacketReceivedResult onPacketReceived(StructureControl structureControl, NetworkPacket packet, StructureControl source, long flags);
}