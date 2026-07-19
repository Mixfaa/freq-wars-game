package com.mixfa.freq_wars.api.model.control;

import com.mixfa.freq_wars.api.model.FrequencyFunction;

public interface JammerControlUnit {
    FrequencyFunction frequencyFunction();

    void setFrequencyFunction(FrequencyFunction frequencyFunction);
}