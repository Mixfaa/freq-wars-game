package com.mixfa.freq_wars.internal.logic.ui.contextmenu;

import com.mixfa.freq_wars.api.enumeration.ResourceConversion;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.enumeration.Technology;
import com.mixfa.freq_wars.internal.logic.industry.ResearchSystem;
import com.mixfa.freq_wars.internal.logic.inventory.CloudStorageSystem;
import java.util.Map;
import imgui.ImGui;
import imgui.type.ImInt;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProductionTreeTableTest {
    @Test
    void searchAcceptsDisplayNamesAndEnumNames() {
        assertTrue(ProductionTreeTable.matches(ResourceType.RAW_TRAFFIC, " raw tra "));
        assertTrue(ProductionTreeTable.matches(ResourceConversion.PARSE_RAW_TRAFFIC, "RAW_TRAFFIC"));
        assertFalse(ProductionTreeTable.matches(ResourceType.METADATA, "traffic"));
    }

    @Test
    void cyclesRoundUpUsingTheRequestedOutput() {
        var parse = ResourceConversion.PARSE_RAW_TRAFFIC;
        assertEquals(1, ProductionTreeTable.cycles(parse, ResourceType.HARDWARE_SCRAP, 8));
        assertEquals(4, ProductionTreeTable.cycles(parse, ResourceType.METADATA, 8));
        assertEquals(5, ProductionTreeTable.cycles(parse, ResourceType.METADATA, 9));
    }

    @Test
    void everyPageRendersWithoutTheDesktopBackend() {
        ImGui.createContext();
        com.mixfa.freq_wars.internal.logic.ui.CyberTheme.apply();
        try {
            var io = ImGui.getIO();
            io.setIniFilename(null);
            io.setDisplaySize(1024, 768);
            io.getFonts().getTexDataAsRGBA32(new ImInt(), new ImInt());
            var stock = new CloudStorageSystem(null, null, null) {
                @Override public Map<ResourceType, Long> resourcesUnsafe() { return Map.of(); }
            };
            var research = new ResearchSystem(stock, null);
            research.select(Technology.SOLAR);
            ImGui.newFrame();
            ImGui.setNextWindowSize(950, 585);
            assertFalse(new TechnologyMenu(research, stock).renderWindow());
            ImGui.render();
            assertTrue(ImGui.getDrawData().getTotalVtxCount() > 0);
            for (var resource : ResourceType.values()) render(new ProductionTreeTable(resource));
            for (var recipe : ResourceConversion.values()) render(new ProductionTreeTable(recipe));
        } finally {
            ImGui.destroyContext();
        }
    }

    private void render(ProductionTreeTable page) {
        ImGui.newFrame();
        page.showLevels(3);
        ImGui.setNextWindowSize(940, 620);
        assertFalse(page.renderWindow());
        ImGui.render();
        assertTrue(ImGui.getDrawData().getTotalVtxCount() > 0);
    }
}
