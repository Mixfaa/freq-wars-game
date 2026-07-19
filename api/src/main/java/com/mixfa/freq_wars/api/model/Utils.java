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
}