package com.mixfa.freq_wars.api.network;

import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.model.NetworkPacket;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.nsdata.NetworkStructData.NumberData;
import com.mixfa.freq_wars.api.nsdata.NetworkStructData.ResourceData;
import com.mixfa.freq_wars.api.utils.Utils;

/**
 * Pure read-only Factorio-style fair demand scoring:
 * - Active consumers (rate > 0 in ResourceData) rank ahead of passive storage.
 * - Empty consumers are scheduled by weighted wait time (waitSteps * rate).
 * - Buffered consumers are ranked by lowest runway ((current + incoming) / rate).
 */
final class FairDemandScorer {
    private FairDemandScorer() {
    }

    static long acceptedAmount(StructureControl target, ResourceType type) {
        if (target.findFirstDataOfClass(ResourceData.class) != null) {
            return DemandCalculator.directRequestedAmount(target, type);
        }
        return Math.max(0L, target.freeInventorySpace() - target.totalIncomingAmount());
    }

    static boolean test(StructureControl target, NetworkPacket packet) {
        if (!target.isEnabled() || !target.isHealthy()) return false;
        if (Utils.unwrapPacket(packet) instanceof ResourceToken token) {
            return acceptedAmount(target, token.resourceType()) > 0;
        }
        return true;
    }

    static double score(StructureControl target, NetworkPacket packet) {
        if (!(Utils.unwrapPacket(packet) instanceof ResourceToken token)) return 0.0;
        var type = token.resourceType();
        double rate = ResourceData.rateOf(target, type);
        long effectiveStock = target.resources().getOrDefault(type, 0L) + target.incomingAmount(type);
        long waitSteps = waitSteps(target.id(), type);

        if (rate > 0.0) {
            double logWait = Math.log1p(waitSteps * rate);
            double rateTieBreak = 1e-3 * Math.log1p(rate);
            if (effectiveStock <= 0) {
                return 200_000.0 + Math.min(90_000.0, 2_000.0 * logWait) + rateTieBreak;
            }
            double runwaySeconds = effectiveStock / rate;
            return 100_000.0 / (1.0 + runwaySeconds) + Math.min(900.0, 20.0 * logWait) + rateTieBreak;
        }

        return passiveStorageScore(target, effectiveStock, waitSteps);
    }

    private static long waitSteps(int targetId, ResourceType type) {
        var history = DispatchHistory.current();
        if (history == null) return 1L;
        long nowSeq = history.currentSeq(type);
        long lastSeq = history.lastDispatchedSeq(targetId, type);
        return Math.max(1L, nowSeq - lastSeq + 1L);
    }

    private static double passiveStorageScore(StructureControl target, long effectiveStock, long waitSteps) {
        long free = Math.max(0L, target.freeInventorySpace() - target.totalIncomingAmount());
        var limitData = target.findFirstDataOfClass(NumberData.class, DemandCalculator.STOCK_LIMIT);
        double fillRatio;
        if (limitData != null && limitData.getValue().longValue() > 0) {
            fillRatio = Math.min(1.0, (double) effectiveStock / limitData.getValue().longValue());
        } else if (target.isCloudStorage() || free == Long.MAX_VALUE) {
            fillRatio = 1.0;
        } else {
            long cap = effectiveStock + free;
            fillRatio = cap <= 0 ? 1.0 : (double) effectiveStock / cap;
        }
        double cloudPenalty = target.isCloudStorage() ? -10_000.0 : 0.0;
        double recencyBonus = Math.min(900.0, 20.0 * Math.log1p(waitSteps));
        return cloudPenalty - 50_000.0 * fillRatio + recencyBonus - 1_000.0;
    }
}
