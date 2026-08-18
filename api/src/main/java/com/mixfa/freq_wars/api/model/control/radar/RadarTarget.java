package com.mixfa.freq_wars.api.model.control.radar;

import com.mixfa.freq_wars.api.model.FrequencyFunction;

public interface RadarTarget {
    int posX();
    int posY();
    float distance();
    FrequencyFunction healthFreq();
}