package com.mixfa.freq_wars.internal.logic.ui;

import com.badlogic.ashley.core.EntitySystem;
import com.mixfa.freq_wars.internal.logic.core.StructureImplOptions;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.mixfa.freq_wars.api.core.Game;
import com.mixfa.freq_wars.internal.logic.code_execution.CodeExecutionSystem;
import com.mixfa.freq_wars.internal.logic.ui.CopypasteBuffer;
import com.mixfa.freq_wars.internal.logic.inventory.StructureSystem;
import com.mixfa.freq_wars.internal.logic.resource.ResourceProcessingSystem;
import com.mixfa.freq_wars.internal.logic.serialization.SerializationSystem;
import com.mixfa.freq_wars.internal.logic.structure.MapSystem;
import com.mixfa.freq_wars.internal.logic.upgrade.StructureUpdateSystem;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkModel;

public record SystemsContainer(
        Game game,
        StructureImplOptions options,
        CopypasteBuffer clipboard,
        CodeExecutionSystem codeExecutionSystem,
        StructureSystem structureSystem,
        MapSystem mapSystem,
        NetworkModel networkModel,
        SerializationSystem serializationSystem,
        ResourceProcessingSystem resourceProcessingSystem,
        StructureUpdateSystem structureUpdateSystem,
        OrthographicCamera camera,
        ErrorDisplay errorDisplay,
        NotificationDisplay notificationDisplay,
        UIServicesContainer uiServicesContainer
)  {
}
