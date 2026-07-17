package com.mixfa.freq_wars.internal.logic.ui;

import com.mixfa.freq_wars.internal.logic.code_execution.CodeExecutionSystem;
import com.mixfa.freq_wars.internal.logic.group.GroupSystem;
import com.mixfa.freq_wars.internal.logic.inventory.InventorySystem;
import com.mixfa.freq_wars.internal.logic.structure.MapSystem;
import com.mixfa.freq_wars.internal.logic.wire.OpticFiberSystem;

public record SystemsContainer(
        CodeExecutionSystem codeExecutionSystem,
        InventorySystem inventorySystem,
        MapSystem mapSystem,
        GroupSystem groupSystem,
        OpticFiberSystem opticFiberSystem,
        ErrorDisplay errorDisplay
) {
}
