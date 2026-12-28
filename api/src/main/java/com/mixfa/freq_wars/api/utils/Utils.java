package com.mixfa.freq_wars.api.utils;

import com.mixfa.freq_wars.api.model.*;

import java.util.Locale;

public final class Utils {
    private Utils() {
    }

    public static NetworkPacket unwrapPacket(NetworkPacket token) {
        while (token instanceof WrappedNetworkPacket<?> routed)
            token = routed.networkPacket();

        return token;
    }

    public static <T> T next(T[] values, int ordinal) {
        ++ordinal;
        if (ordinal < values.length)
            return values[ordinal];

        return values[values.length - 1];
    }

    public static boolean arrayNotContains(int[] array, int value) {
        return !arrayContains(array, value);
    }

    public static boolean arrayContains(int[] array, int value) {
        for (var t : array)
            if (t == value)
                return true;
        return false;
    }

    public static float distanceSq(float x1, float y1, float x2, float y2) {
        var xx = x1 - x2;
        var yy = y1 - y2;
        return xx * xx + yy * yy;
    }


    public static float distance(float x1, float y1, float x2, float y2) {
        return (float) Math.sqrt(distanceSq(x1, y1, x2, y2));
    }

    public static String formatEnumName(Enum<?> item) {
        var text = item.name().replace('_', ' ').toLowerCase(Locale.ROOT);
        return Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }

}
