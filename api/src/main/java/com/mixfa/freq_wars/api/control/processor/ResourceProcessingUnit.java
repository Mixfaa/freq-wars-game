package com.mixfa.freq_wars.api.control.processor;

import com.mixfa.freq_wars.api.enumeration.ResourceConvertion;
import com.mixfa.freq_wars.api.control.ControlUnit;

public interface ResourceProcessingUnit extends ControlUnit {
    ResourceConvertion getConversion();

    void setConversion(ResourceConvertion resourceConvertion);

    boolean isWorking();
}