package com.mixfa.freq_wars.api.nsdata;

import com.mixfa.freq_wars.api.enumeration.RoutingType;
import com.mixfa.freq_wars.api.model.NetworkPacket;
import com.mixfa.freq_wars.api.model.PacketRoutingPredicate;
import com.mixfa.freq_wars.api.network.RoutingTargetSelector;
import com.mixfa.freq_wars.api.network.StructureControl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public record RoutingSettings(
    List<PacketRoutingPredicate> predicates,
    List<RoutingTargetSelector> targetSelectors
) {
    public RoutingSettings() {
        this(new ArrayList<>(), new ArrayList<>());
    }

    public RoutingType routingTypeFor(NetworkPacket packet, StructureControl currentStruct) {
        for (PacketRoutingPredicate predicate : predicates) {
            var result = predicate.shouldRoute(packet, currentStruct);
            if (result == RoutingType.SKIP)
                continue;
            return result;
        }

        return RoutingType.SKIP;
    }

    private boolean targetMatches(NetworkPacket packet, StructureControl currentStruct, StructureControl targetStruct) {
        for (RoutingTargetSelector targetSelector : targetSelectors) {
            if (targetSelector.test(currentStruct, targetStruct, packet))
                return true;
        }
        return false;
    }

    public List<StructureControl> selectTargets(NetworkPacket packet, StructureControl currentStruct, List<StructureControl> possibleTargets) {
        return possibleTargets.stream()
            .filter(target -> targetMatches(packet, currentStruct, target))
            .toList();
    }
}
