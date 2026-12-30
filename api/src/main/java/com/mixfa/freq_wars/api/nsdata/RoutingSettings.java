package com.mixfa.freq_wars.api.nsdata;

import com.mixfa.freq_wars.api.enumeration.RoutingType;
import com.mixfa.freq_wars.api.model.NetworkPacket;
import com.mixfa.freq_wars.api.model.PacketRoutingPredicate;
import com.mixfa.freq_wars.api.network.RoutingObserver;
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
    private List<RoutingObserver> observers;
    private boolean packetsMustMatchFully;
    private boolean targetsMustMatchFully;

    public RoutingSettings(
        List<PacketRoutingPredicate> predicates,
        List<RoutingTargetSelector> targetSelectors,
        List<RoutingObserver> observers,
        boolean packetsMustMatchFully,
        boolean targetsMustMatchFully
    ) {
        this.predicates = predicates;
        this.targetSelectors = targetSelectors;
        this.observers = observers;
        this.packetsMustMatchFully = packetsMustMatchFully;
        this.targetsMustMatchFully = targetsMustMatchFully;
    }

    public RoutingSettings(
        List<PacketRoutingPredicate> predicates,
        List<RoutingTargetSelector> targetSelectors,
        boolean packetsMustMatchFully,
        boolean targetsMustMatchFully
    ) {
        this(predicates, targetSelectors, new ArrayList<>(), packetsMustMatchFully, targetsMustMatchFully);
    }

    public RoutingSettings() {
        this(new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), false, false);
    }

    public List<RoutingObserver> observers() {
        if (observers == null) observers = new ArrayList<>();
        return observers;
    }

    public void notifyRouted(StructureControl source, StructureControl target, NetworkPacket packet) {
        if (observers == null || observers.isEmpty()) return;
        for (RoutingObserver observer : observers) {
            observer.onRouted(source, target, packet);
        }
    }

    public RoutingType routingTypeFor(NetworkPacket packet, StructureControl currentStruct) {
        if (predicates.isEmpty()) return RoutingType.SKIP;
        if (packetsMustMatchFully) {
            for (PacketRoutingPredicate predicate : predicates) {
                if (predicate.shouldRoute(packet, currentStruct) != RoutingType.ROUTE)
                    return RoutingType.SKIP;
            }
            return RoutingType.ROUTE;
        } else {
            for (PacketRoutingPredicate predicate : predicates) {
                if (predicate.shouldRoute(packet, currentStruct) == RoutingType.ROUTE)
                    return RoutingType.ROUTE;
            }
            return RoutingType.SKIP;
        }
    }

    public void copyTo(RoutingSettings dst) {
        dst.predicates.clear();
        dst.targetSelectors.clear();
        dst.observers().clear();
        dst.predicates.addAll(predicates);
        dst.targetSelectors.addAll(targetSelectors);
        dst.observers().addAll(observers());
        dst.packetsMustMatchFully = packetsMustMatchFully;
        dst.targetsMustMatchFully = targetsMustMatchFully;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (RoutingSettings) obj;
        return Objects.equals(this.predicates, that.predicates) &&
            Objects.equals(this.targetSelectors, that.targetSelectors) &&
            Objects.equals(this.observers(), that.observers()) &&
            this.packetsMustMatchFully == that.packetsMustMatchFully &&
            this.targetsMustMatchFully == that.targetsMustMatchFully;
    }

    @Override
    public int hashCode() {
        return Objects.hash(predicates, targetSelectors, observers(), packetsMustMatchFully, targetsMustMatchFully);
    }

    @Override
    public String toString() {
        return "RoutingSettings[" +
            "predicates=" + predicates + ", " +
            "targetSelectors=" + targetSelectors + ", " +
            "observers=" + observers() + ", " +
            "packetsMustMatchFully=" + packetsMustMatchFully + ", " +
            "targetsMustMatchFully=" + targetsMustMatchFully + ']';
    }

}
