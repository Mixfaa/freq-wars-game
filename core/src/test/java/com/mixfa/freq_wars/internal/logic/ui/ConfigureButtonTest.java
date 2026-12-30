package com.mixfa.freq_wars.internal.logic.ui;

import com.mixfa.freq_wars.internal.logic.core.EntityFactory;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.internal.logic.events.GameEvent;
import com.mixfa.freq_wars.internal.logic.events.LogComponent;
import imgui.ImGui;
import imgui.type.ImInt;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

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

    @Test
    void clearLogButtonEmptiesEntityLog() {
        ImGui.createContext();
        try {
            var io = ImGui.getIO();
            io.setIniFilename(null);
            io.setDisplaySize(1024, 768);
            io.setDeltaTime(0.05f);
            io.getFonts().getTexDataAsRGBA32(new ImInt(), new ImInt());
            var entity = new EntityFactory().createPlayerEntity(0);
            var log = LogComponent.mapper.get(entity);
            log.add(new GameEvent.Produced(0, ResourceType.WIRE, 4));
            assertEquals(1, log.entries().size());

            // Frame 1: create window and record exact cursor position where "Clear log" button starts.
            ImGui.newFrame();
            ImGui.setNextWindowPos(0, 0);
            ImGui.setNextWindowSize(400, 300);
            ImGui.begin("Log test");
            float buttonX = ImGui.getCursorScreenPosX() + 10f;
            float buttonY = ImGui.getCursorScreenPosY() + 8f;
            UiUtils.renderLog(entity);
            ImGui.end();
            ImGui.render();

            // Frame 2: hover button.
            io.addMousePosEvent(buttonX, buttonY);
            ImGui.newFrame();
            ImGui.setNextWindowPos(0, 0);
            ImGui.setNextWindowSize(400, 300);
            ImGui.begin("Log test");
            UiUtils.renderLog(entity);
            ImGui.end();
            ImGui.render();

            // Frame 3: press mouse button.
            io.addMouseButtonEvent(0, true);
            ImGui.newFrame();
            ImGui.setNextWindowPos(0, 0);
            ImGui.setNextWindowSize(400, 300);
            ImGui.begin("Log test");
            UiUtils.renderLog(entity);
            ImGui.end();
            ImGui.render();

            // Frame 4: release mouse button to click "Clear log".
            io.addMouseButtonEvent(0, false);
            ImGui.newFrame();
            ImGui.setNextWindowPos(0, 0);
            ImGui.setNextWindowSize(400, 300);
            ImGui.begin("Log test");
            UiUtils.renderLog(entity);
            ImGui.end();
            ImGui.render();

            assertTrue(log.entries().isEmpty());
        } finally {
            ImGui.destroyContext();
        }
    }
}
