package com.mixfa.freq_wars.api.model.control;

import com.mixfa.freq_wars.api.model.ResourceConvertion;
import com.mixfa.freq_wars.api.model.Structure;

public interface ResourceProcessingUnit extends Structure {
    ResourceConvertion getConversion();
    void setConversion(ResourceConvertion resourceConvertion);
    boolean isWorking();
}
