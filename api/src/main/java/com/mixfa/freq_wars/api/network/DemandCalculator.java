package com.mixfa.freq_wars.api.network;

import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.nsdata.NetworkStructData.ConnectionSelectData;
import com.mixfa.freq_wars.api.nsdata.NetworkStructData.NumberData;
import com.mixfa.freq_wars.api.nsdata.NetworkStructData.ResourceData;

import java.util.HashSet;
import java.util.Set;

import static com.mixfa.freq_wars.api.enumeration.StructureType.*;

/**
 * Shared read-only demand and port eligibility calculations used by both selectors and built-in routers.
 */
public final class DemandCalculator {
    public static final String STOCK_LIMIT = "supply.target";

    private DemandCalculator() {
    }

    public static boolean isRelay(StructureControl port) {
        var type = port.structureType();
        return type == DATABASE || type == TRANSMITTER || type == OUTPOST;
    }

    public static boolean isRequestedLocally(StructureControl ctrl, ResourceType type) {
        return ctrl.findFirstDataOfClass(ResourceData.class,
            data -> data.getResourceTypes().contains(type)) != null;
    }

    public static boolean eligiblePort(StructureControl port, StructureControl source, ConnectionSelectData outputs) {
        return port != source && outputs.isEnabled(port) && port.isEnabled() && port.isHealthy();
    }

    private static boolean hasEnabledHandler(StructureControl port) {
        for (var handler : port.packetHandlers())
            if (handler.enabled) return true;
        return false;
    }

    private static long saturatedAdd(long a, long b) {
        long sum = a + b;
        return sum < 0 ? Long.MAX_VALUE : sum;
    }

    /** Amount of {@code type} that {@code port} directly requests via its own ResourceData and stock threshold. */
    public static long directRequestedAmount(StructureControl port, ResourceType type) {
        long free = port.freeInventorySpace() - port.totalIncomingAmount();
        if (free <= 0) return 0;
        var requested = port.findFirstDataOfClass(ResourceData.class, data -> data.getResourceTypes().contains(type));
        if (requested == null) return 0;
        var limit = port.findFirstDataOfClass(NumberData.class, STOCK_LIMIT);
        if (limit == null || limit.getValue().longValue() <= 0) return free;
        long current = port.resources().getOrDefault(type, 0L) + port.incomingAmount(type);
        long needed = limit.getValue().longValue() - current;
        return Math.min(free, Math.max(0, needed));
    }

    /** Amount of {@code type} requested directly by {@code port} or transitively through downstream relays. */
    public static long requestedAmount(StructureControl port, ResourceType type) {
        return requestedAmount(port, type, new HashSet<>());
    }

    public static long requestedAmount(StructureControl port, ResourceType type, Set<Integer> visited) {
        if (!visited.add(port.id())) return 0;
        long free = port.freeInventorySpace() - port.totalIncomingAmount();
        if (free <= 0) return 0;
        long direct = directRequestedAmount(port, type);
        if (direct > 0) return direct;
        // If the port defines explicit ResourceData, honor its configured request set instead of inferring relay demand.
        if (port.findFirstDataOfClass(ResourceData.class) != null) return 0;
        if (!isRelay(port) || !hasEnabledHandler(port)) return 0;

        var portOutputs = port.findFirstDataOfClassOr(ConnectionSelectData.class, ConnectionSelectData.AllEnabled.instance);
        long downstream = 0;
        for (var next : port.ports().outputs()) {
            if (!eligiblePort(next, port, portOutputs)) continue;
            long need = requestedAmount(next, type, visited);
            if (need <= 0) continue;
            downstream = saturatedAdd(downstream, need);
            if (downstream >= free) break;
        }
        long buffered = port.resources().getOrDefault(type, 0L) + port.incomingAmount(type);
        return Math.min(free, Math.max(0, downstream - buffered));
    }
}
