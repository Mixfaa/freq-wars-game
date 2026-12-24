package com.mixfa.freq_wars.internal.logic.wire;

import com.mixfa.freq_wars.api.model.NetworkPacket;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.RoutedNetworkPacket;
import com.mixfa.freq_wars.api.network.PacketReceivedResult;
import com.mixfa.freq_wars.internal.logic.inventory.StructureControlImpl;
import com.mixfa.freq_wars.internal.utils.Utils;

public class PacketDispatcher {
    public static void dispatch(NetworkPacket packet,
                                StructureControlImpl struct,
                                StructureControlImpl source,
                                long flags) {

        if (packet instanceof RoutedNetworkPacket<?> routed) {
            if (routed.routingData().destination() == struct.id()) {
                packet = routed.packet();
            } else {
                var nextNode = routed.routingData().findNext(struct.id(), struct.ports());
                if (nextNode.isPresent()) {
                    struct.queueSend(nextNode.get(), routed, flags);
                    return;
                }
            }
        }

        for (var packetHandler : struct.packetHandlers()) {
            if (!packetHandler.enabled) continue;

            var result = PacketReceivedResult.SKIPPED;
            try {
                result = packetHandler.onPacketReceived(struct, packet, source, flags);
            } catch (Exception ex) {
                Utils.dispatchException(ex, struct.entity);
            }

            if (result == PacketReceivedResult.PROCESSED)
                return;
        }

        if (packet instanceof ResourceToken token && !token.consumed())
            try {
                struct.putToken(token);
            } catch (Exception ex) {
                Utils.dispatchException(ex, struct.entity);
            }
    }
}
