package com.mixfa.freq_wars.api.model;

public record TickDuration(int ticks) {
    public static TickDuration of(int ticks) {
        return new TickDuration(ticks);
    }
}
