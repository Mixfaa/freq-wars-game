package com.mixfa.freq_wars.internal.utils;

public class Utils {
    private Utils() {}

    public static void checkPos(int x, int y) {
        if (x < 0 || x >= GameConstants.WORLD_WIDTH) throw new IllegalStateException("x out of bounds");
        if (y < 0 || y >= GameConstants.WORLD_HEIGHT) throw new IllegalStateException("y out of bounds");
    }
}
