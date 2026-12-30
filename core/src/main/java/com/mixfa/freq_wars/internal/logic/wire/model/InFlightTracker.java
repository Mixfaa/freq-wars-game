package com.mixfa.freq_wars.internal.logic.wire.model;

import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.RoutedResourceToken;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

/** Tracks resource amounts currently queued in transit per destination structure. */
final class InFlightTracker {
    private final Map<Integer, EnumMap<ResourceType, Long>> inFlight = new HashMap<>();

    void track(TransferRequest request) {
        int targetId;
        ResourceType type;
        long amount;
        if (request.packet instanceof RoutedResourceToken rrt) {
            targetId = rrt.routingData().destination();
            type = rrt.resourceType();
            amount = rrt.amount();
        } else if (request.packet instanceof ResourceToken rt) {
            targetId = request.dst.id();
            type = rt.resourceType();
            amount = rt.amount();
        } else {
            return;
        }
        if (amount <= 0) return;
        request.trackInFlight(targetId, type, amount);
        inFlight.computeIfAbsent(targetId, _ -> new EnumMap<>(ResourceType.class))
            .merge(type, amount, Long::sum);
    }

    void clear(TransferRequest request) {
        if (request.inFlightAmount <= 0 || request.inFlightResource == null) return;
        var perType = inFlight.get(request.inFlightTargetId);
        if (perType != null) {
            long updated = perType.getOrDefault(request.inFlightResource, 0L) - request.inFlightAmount;
            if (updated <= 0) perType.remove(request.inFlightResource);
            else perType.put(request.inFlightResource, updated);
            if (perType.isEmpty()) inFlight.remove(request.inFlightTargetId);
        }
        request.trackInFlight(0, null, 0);
    }

    long incomingAmount(int targetId, ResourceType type) {
        var perType = inFlight.get(targetId);
        return perType == null ? 0L : perType.getOrDefault(type, 0L);
    }

    long totalIncomingAmount(int targetId) {
        var perType = inFlight.get(targetId);
        if (perType == null || perType.isEmpty()) return 0L;
        long total = 0L;
        for (long amount : perType.values()) total += amount;
        return total;
    }

    void removeTarget(int targetId) {
        inFlight.remove(targetId);
    }

    void clearAll() {
        inFlight.clear();
    }
}
