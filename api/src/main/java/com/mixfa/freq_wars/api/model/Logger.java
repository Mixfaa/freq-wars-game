package com.mixfa.freq_wars.api.model;

public interface Logger {
    void println(Object msg);

    void logException(Exception e);
}