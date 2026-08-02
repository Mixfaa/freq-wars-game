package com.mixfa.freq_wars.api.model.serialization;

import com.mixfa.freq_wars.api.model.control.StructureControl;

public interface StructureLookup {
    StructureControl findById(int id);
}
