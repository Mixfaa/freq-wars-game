package com.mixfa.freq_wars.api.nsdata;

import com.mixfa.freq_wars.api.enumeration.RoutingType;
import com.mixfa.freq_wars.api.model.NetworkPacket;
import com.mixfa.freq_wars.api.model.PacketRoutingPredicate;
import com.mixfa.freq_wars.api.network.RoutingTargetSelector;
import com.mixfa.freq_wars.api.network.StructureControl;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Getter
@Setter
@Accessors(fluent = true)
public final class RoutingSettings {
    private final List<PacketRoutingPredicate> predicates;
    private final List<RoutingTargetSelector> targetSelectors;
    private boolean packetsMustMatchFully;
    private boolean targetsMustMatchFully;

    public RoutingSettings(
        List<PacketRoutingPredicate> predicates,
        List<RoutingTargetSelector> targetSelectors,
        boolean packetsMustMatchFully,
        boolean targetsMustMatchFully
    ) {
        this.predicates = predicates;
        this.targetSelectors = targetSelectors;
        this.packetsMustMatchFully = packetsMustMatchFully;
        this.targetsMustMatchFully = targetsMustMatchFully;
    }

    public RoutingSettings() {
        this(new ArrayList<>(), new ArrayList<>(), false, false);
    }

    public RoutingType routingTypeFor(NetworkPacket packet, StructureControl currentStruct) {
        if (packetsMustMatchFully) {
            for (PacketRoutingPredicate predicate : predicates) {
                var result = predicate.shouldRoute(packet, currentStruct);
                if (result != RoutingType.ROUTE)
                    return RoutingType.SKIP;
                return result;
            }
        } else {
            for (PacketRoutingPredicate predicate : predicates) {
                var result = predicate.shouldRoute(packet, currentStruct);
                if (result == RoutingType.ROUTE)
                    return RoutingType.ROUTE;
                return result;
            }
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

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (RoutingSettings) obj;
        return Objects.equals(this.predicates, that.predicates) &&
            Objects.equals(this.targetSelectors, that.targetSelectors) &&
            this.packetsMustMatchFully == that.packetsMustMatchFully &&
            this.targetsMustMatchFully == that.targetsMustMatchFully;
    }

    @Override
    public int hashCode() {
        return Objects.hash(predicates, targetSelectors, packetsMustMatchFully, targetsMustMatchFully);
    }

    @Override
    public String toString() {
        return "RoutingSettings[" +
            "predicates=" + predicates + ", " +
            "targetSelectors=" + targetSelectors + ", " +
            "packetsMustMatchFully=" + packetsMustMatchFully + ", " +
            "targetsMustMatchFully=" + targetsMustMatchFully + ']';
    }

}
