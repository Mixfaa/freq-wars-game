package com.mixfa.freq_wars.api.model;


public class GameException extends RuntimeException {
    public GameException(String message) {
        super(message, new Throwable(message));
    }

    public GameException(String message, Throwable cause) {
        super(message, cause);
    }
}
