package com.mixfa.freq_wars.api.model;

import com.mixfa.freq_wars.api.control.Ports;
import com.mixfa.freq_wars.api.network.StructureControl;

import java.util.HashSet;
import java.util.Optional;
import java.util.OptionalInt;

public value record RoutingData(int[] route) {
    public RoutingData {
        if (route.length == 0) throw new IllegalArgumentException("Empty route");
        route = route.clone();
        var seen = new HashSet<Integer>();
        for (int id : route)
            if (!seen.add(id)) throw new IllegalArgumentException("Routing loop at " + id);
    }

    @Override public int[] route() { return route.clone(); }

    public int source() { return route[0]; }
    public int destination() { return route[route.length - 1]; }
    public boolean isDestination(int id) { return destination() == id; }

    public int length() {
        return route.length;
    }

    public OptionalInt findNext(int currentStructId) {
        for (int i = 0; i + 1 < route.length; i++)
            if (route[i] == currentStructId) return OptionalInt.of(route[i + 1]);
        return OptionalInt.empty();
    }

    public <T extends StructureControl> Optional<T> findNext(int currentStructureId, Ports<T> ports) {
        var nextId = findNext(currentStructureId);
        if (nextId.isEmpty()) return Optional.empty();

        var port = ports.findById(nextId.getAsInt());
        return Optional.ofNullable(port);
    }
}
