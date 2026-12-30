package com.mixfa.freq_wars.api.network;

import com.mixfa.freq_wars.api.model.NetworkPacket;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.nsdata.NetworkStructData.ChannelData;
import com.mixfa.freq_wars.api.nsdata.NetworkStructData.ResourceData;
import com.mixfa.freq_wars.api.utils.Utils;

import java.util.Set;

/** Shared Pub-Sub channel matching, buffer loop prevention, and priority scoring. */
final class ChannelRouting {
    private static final double PRIORITY_WEIGHT = 1_000_000.0;

    private ChannelRouting() {
    }

    static boolean matchesAny(StructureControl source, StructureControl target, NetworkPacket packet, Set<String> candidateChannels) {
        if (candidateChannels.isEmpty()) return false;
        var dstBus = target.findFirstDataOfClass(ChannelData.class);
        if (dstBus == null || dstBus.getSubscribeChannels().isEmpty()) return false;
        var srcBus = source.findFirstDataOfClass(ChannelData.class);
        boolean srcAcceptsPacket = acceptsPacket(source, packet);

        for (String channel : candidateChannels) {
            if (!dstBus.getSubscribeChannels().contains(channel)) continue;
            // Buffer nodes (subscribed to the same channel AND accepting this packet type) only forward to strictly higher priority targets.
            boolean srcIsBuffer = srcBus != null && srcAcceptsPacket && srcBus.getSubscribeChannels().contains(channel);
            if (srcIsBuffer && dstBus.getPriority() <= srcBus.getPriority()) continue;
            return true;
        }
        return false;
    }

    static boolean matchesPublished(StructureControl source, StructureControl target, NetworkPacket packet) {
        var srcBus = source.findFirstDataOfClass(ChannelData.class);
        if (srcBus == null || srcBus.getPublishChannels().isEmpty()) return false;
        return matchesAny(source, target, packet, srcBus.getPublishChannels());
    }

    static double priorityScore(StructureControl target) {
        var dstBus = target.findFirstDataOfClass(ChannelData.class);
        return dstBus == null ? 0.0 : dstBus.getPriority() * PRIORITY_WEIGHT;
    }

    private static boolean acceptsPacket(StructureControl source, NetworkPacket packet) {
        if (Utils.unwrapPacket(packet) instanceof ResourceToken token) {
            if (source.findFirstDataOfClass(ResourceData.class) != null) {
                return DemandCalculator.isRequestedLocally(source, token.resourceType());
            }
        }
        return true;
    }
}
