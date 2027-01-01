package com.mixfa.freq_wars.internal.logic.wire.model;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Stores user-edited orthogonal bend coordinates for connections, keyed by canonical undirected structure ID pairs.
 * Each value is a packed array of interior bend tile coordinates {@code [x0, y0, x1, y1, ...]} ordered from
 * {@code min(idA, idB)} toward {@code max(idA, idB)}.
 */
public final class LinkRoutes {
    public record LinkKey(int a, int b) {
        public static LinkKey of(int first, int second) {
            return first <= second ? new LinkKey(first, second) : new LinkKey(second, first);
        }
    }

    private final Map<LinkKey, int[]> routes = new HashMap<>();

    public int[] get(int idA, int idB) {
        return routes.get(LinkKey.of(idA, idB));
    }

    public boolean hasCustomRoute(int idA, int idB) {
        return routes.containsKey(LinkKey.of(idA, idB));
    }

    public void set(int idA, int idB, int[] interiorBends) {
        var key = LinkKey.of(idA, idB);
        if (interiorBends == null) {
            routes.remove(key);
            return;
        }
        if ((interiorBends.length & 1) != 0)
            throw new IllegalArgumentException("Interior bends must contain x,y coordinate pairs");
        routes.put(key, Arrays.copyOf(interiorBends, interiorBends.length));
    }

    public void remove(int idA, int idB) {
        routes.remove(LinkKey.of(idA, idB));
    }

    public void removeAllFor(int id) {
        routes.keySet().removeIf(key -> key.a() == id || key.b() == id);
    }

    public void clear() {
        routes.clear();
    }

    public boolean isEmpty() {
        return routes.isEmpty();
    }

    public int size() {
        return routes.size();
    }

    public Map<LinkKey, int[]> entries() {
        return Collections.unmodifiableMap(routes);
    }

    public void restore(Map<LinkKey, int[]> saved) {
        routes.clear();
        if (saved == null) return;
        for (var entry : saved.entrySet()) {
            var bends = entry.getValue();
            if (bends == null || (bends.length & 1) != 0) continue;
            routes.put(entry.getKey(), Arrays.copyOf(bends, bends.length));
        }
    }
}
