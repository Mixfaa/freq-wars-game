package com.mixfa.freq_wars.api.model;

import java.util.List;
import java.util.Set;

import com.mixfa.freq_wars.api.model.control.NetworkStructure;

public final class Utils {
    private Utils() {
    }

    public static <T> T next(T[] values, int ordinal) {
        return values[(ordinal + 1) % values.length];
    }

    public static Set<? extends NetworkStructure> findConnectiions(NetworkStructure target,
            List<? extends NetworkStructure> table) {
        for (var node : table) {
            if (node == target)
                return target.connections();
        }

        return Set.of();
    }
}
