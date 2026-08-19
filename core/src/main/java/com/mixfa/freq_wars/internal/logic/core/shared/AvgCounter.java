package com.mixfa.freq_wars.internal.logic.core.shared;

public class AvgCounter {
    private int total = 0;

    public int accept(int value) {
        total += value;
        total /= 2;

        return total;
    }
}