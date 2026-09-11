package com.mixfa.freq_wars.api.network;

import com.mixfa.freq_wars.api.model.NetworkPacket;

public interface PacketHandler {
    PacketReceivedResult onPacketReceived(StructureControl structureControl, NetworkPacket packet, StructureControl source, long flags);
}