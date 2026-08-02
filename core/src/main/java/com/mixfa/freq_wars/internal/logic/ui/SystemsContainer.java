package com.mixfa.freq_wars.internal.logic.ui;

import com.mixfa.freq_wars.internal.logic.code_execution.CodeExecutionSystem;
import com.mixfa.freq_wars.internal.logic.group.GroupSystem;
import com.mixfa.freq_wars.internal.logic.inventory.StructureSystem;
import com.mixfa.freq_wars.internal.logic.serialization.SerializationSystem;
import com.mixfa.freq_wars.internal.logic.structure.MapSystem;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkModel;

public record SystemsContainer(
        CodeExecutionSystem codeExecutionSystem,
        StructureSystem structureSystem,
        MapSystem mapSystem,
        GroupSystem groupSystem,
        NetworkModel networkModel,
        SerializationSystem serializationSystem,
        ErrorDisplay errorDisplay
) {
}