package com.mixfa.freq_wars.api.model;

public final class Utils {
    private Utils() {
    }

    public static <T> T next(T[] values, int ordinal) {
        ++ordinal;
        if (ordinal < values.length)
            return values[ordinal];

        return values[values.length - 1];
    }
}