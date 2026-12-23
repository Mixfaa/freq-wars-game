package com.mixfa.freq_wars.internal.logic.ui;

import com.mixfa.freq_wars.internal.logic.core.EntityFactory;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.internal.logic.events.GameEvent;
import com.mixfa.freq_wars.internal.logic.events.LogComponent;
import imgui.ImGui;
import imgui.type.ImInt;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConfigureButtonTest {
    @Test
    void hoverOpensOnceUntilPointerLeavesAndReturns() {
        ImGui.createContext();
        try {
            var io = ImGui.getIO();
            io.setIniFilename(null);
            io.setDisplaySize(1024, 768);
            io.setDeltaTime(0.05f);
            io.getFonts().getTexDataAsRGBA32(new ImInt(), new ImInt());
            var button = new NetworkEditManipulationMenu.ConfigureButton();
            var entity = new EntityFactory().createPlayerEntity(0);
            int openings = 0;
            for (int i = 0; i < 40; i++) {
                io.addMousePosEvent(i == 20 ? 600 : 25, 40);
                ImGui.newFrame();
                ImGui.setNextWindowPos(0, 0);
                ImGui.setNextWindowSize(400, 300);
                ImGui.begin("Test node");
                if (button.render(null, entity, "Configure node", true, null) != null) openings++;
                UiUtils.renderLog(entity);
                ImGui.end();
                ImGui.render();
                if (i == 19) assertEquals(1, openings);
                LogComponent.mapper.get(entity).add(new GameEvent.Produced(0, ResourceType.WIRE, i));
            }
            assertEquals(2, openings);
        } finally {
            ImGui.destroyContext();
        }
    }
}
