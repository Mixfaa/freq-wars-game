package com.mixfa.freq_wars.api.control;

public enum PortDirection {
    IN,
    OUT,
    BOTH;

    public boolean canSend() {
        return this == OUT || this == BOTH;
    }

    public boolean canReceive() {
        return this == IN || this == BOTH;
    }

    public PortDirection reverse() {
        return switch (this) {
            case IN -> OUT;
            case OUT -> IN;
            case BOTH -> BOTH;
        };
    }
}
