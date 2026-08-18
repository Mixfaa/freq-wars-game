package com.mixfa.freq_wars.api.model.control;

import com.mixfa.freq_wars.api.model.ResourceConvertion;

public interface ResourceProcessingUnit extends ControlUnit {
    ResourceConvertion getConversion();

    void setConversion(ResourceConvertion resourceConvertion);

    boolean isWorking();
}