package com.mixfa.freq_wars.api;

import lombok.Getter;

import java.util.List;

public class RecoverableGameException extends GameException {
    @Getter
    private final List<RecoverableAction> actions;

    public RecoverableGameException(String message, List<RecoverableAction> actions) {
        super(message);
        this.actions = List.copyOf(actions);
    }
}
