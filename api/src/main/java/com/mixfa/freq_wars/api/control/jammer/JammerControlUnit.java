package com.mixfa.freq_wars.api.control.jammer;

import com.mixfa.freq_wars.api.control.ControlUnit;

public interface JammerControlUnit extends ControlUnit {
    void targetTo(float x, float y);
}