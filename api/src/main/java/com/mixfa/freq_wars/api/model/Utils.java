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


    public static float distanceSq(float x1, float y1, float x2, float y2) {
        var xx = x1 - x2;
        var yy = y1 - y2;
        return xx * xx + yy * yy;
    }


    public static float distance(float x1, float y1, float x2, float y2) {
        return (float) Math.sqrt(distanceSq(x1, y1, x2, y2));
    }

}