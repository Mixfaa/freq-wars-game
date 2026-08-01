package com.mixfa.freq_wars.api.model;

public final class Utils {
    private Utils() {
    }

    public static <T> T next(T[] values, int ordinal) {
        return values[(ordinal + 1) % values.length];
    }
}