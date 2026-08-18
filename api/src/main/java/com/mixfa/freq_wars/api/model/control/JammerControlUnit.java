package com.mixfa.freq_wars.api.model.control;

import com.mixfa.freq_wars.api.model.FrequencyFunction;

public interface JammerControlUnit extends ControlUnit {
    FrequencyFunction frequencyFunction();

    void setFrequencyFunction(FrequencyFunction frequencyFunction);
}