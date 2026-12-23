package com.mixfa.freq_wars.api.control.processor;

import com.mixfa.freq_wars.api.enumeration.ResourceConversion;
import com.mixfa.freq_wars.api.control.ControlUnit;

public interface ResourceProcessingUnit extends ControlUnit {
    ResourceConversion getConversion();

    void setConversion(ResourceConversion resourceConvertion);

    boolean isWorking();
}
