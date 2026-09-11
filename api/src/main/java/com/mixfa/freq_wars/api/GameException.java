package com.mixfa.freq_wars.api;


public class GameException extends RuntimeException {
    public GameException(String message) {
        super(message, new Throwable(message));
    }

    public GameException(String message, Throwable cause) {
        super(message, cause);
    }
}