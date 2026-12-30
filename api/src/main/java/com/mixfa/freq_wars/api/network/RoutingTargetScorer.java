package com.mixfa.freq_wars.api.network;

import com.mixfa.freq_wars.api.model.NetworkPacket;

/**
 * Scores candidate routing targets (higher score is preferred; equal scores fall back to shortest hop count).
 */
@FunctionalInterface
public interface RoutingTargetScorer {
    double score(StructureControl source, StructureControl target, NetworkPacket packet);

    RoutingTargetScorer NONE = (_, _, _) -> 0.0;

    static RoutingTargetScorer fromSelector(RoutingTargetSelector selector) {
        return selector instanceof RoutingTargetScorer scorer ? scorer : NONE;
    }
}
