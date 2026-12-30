package com.mixfa.freq_wars.api.network;

import com.mixfa.freq_wars.api.model.NetworkPacket;

public interface PacketHandler {
    PacketReceivedResult onPacketReceived(StructureControl structureControl, NetworkPacket packet, StructureControl source, long flags);

    /**
     * Called periodically while this node has no outgoing transfers queued so handlers
     * can dispatch stored resources without waiting for another packet to arrive.
     */
    default void onTick(StructureControl structureControl) {
    }
}