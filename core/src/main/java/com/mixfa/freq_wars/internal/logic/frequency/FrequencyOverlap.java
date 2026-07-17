package com.mixfa.freq_wars.internal.logic.frequency;

public record FrequencyOverlap(
        float xStart,
        float xEnd
) {
    public boolean isOverlapping(float x) {
        return  x >= xStart && x <= xEnd;
    }
}
