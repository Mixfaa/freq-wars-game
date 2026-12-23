package com.mixfa.freq_wars.internal;

import com.badlogic.gdx.files.FileHandle;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.internal.logic.ui.ResourceIcons;
import com.mixfa.freq_wars.api.enumeration.StructureType;
import com.mixfa.freq_wars.internal.logic.ui.StructureIcons;
import com.mixfa.freq_wars.internal.logic.core.StructureDefinition;
import java.util.HashSet;
import imgui.ImGui;
import imgui.type.ImInt;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FontTest {
    @Test
    void plexMonoKeepsLogicalSizesAtBothDensities() {
        ImGui.createContext();
        try {
            var io = ImGui.getIO();
            io.setIniFilename(null);
            io.setDisplaySize(1300, 800);
            int previousPixels = 0;
            for (int density : new int[]{1, 2}) {
                var title = EntryPoint.loadFonts(new FileHandle("../assets/fonts/ibm-plex/IBM_Plex_Mono"), density);
                var w = new ImInt();
                var h = new ImInt();
                io.getFonts().getTexDataAsRGBA32(w, h);
                assertTrue(w.get() * h.get() > previousPixels);
                previousPixels = w.get() * h.get();
                ImGui.newFrame();
                ImGui.begin("Test");
                assertEquals(18, ImGui.getFontSize());
                assertEquals(ImGui.calcTextSizeX("iiii"), ImGui.calcTextSizeX("WWWW"));
                ImGui.text("Проверка");
                var icons = new HashSet<String>();
                for (var resource : ResourceType.values())
                    assertTrue(icons.add(ResourceIcons.icon(resource)), resource.name());
                for (var type : StructureType.values())
                    assertTrue(icons.add(StructureIcons.icon(type)), type.name());
                assertTrue(icons.add(StructureDefinition.BIG.icon));
                for (var icon : icons) {
                    // Icon glyphs are wider than the mono font fallback.
                    assertTrue(ImGui.calcTextSizeX(icon) > ImGui.calcTextSizeX("?"), icon);
                    ImGui.text(icon);
                }
                ImGui.pushFont(title, 32);
                assertEquals(32, ImGui.getFontSize());
                ImGui.text("FREQ WARS");
                ImGui.popFont();
                ImGui.end();
                ImGui.render();
            }
        } finally {
            ImGui.destroyContext();
        }
    }
}
