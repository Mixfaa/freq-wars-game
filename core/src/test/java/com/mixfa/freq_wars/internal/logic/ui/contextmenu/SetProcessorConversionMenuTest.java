package com.mixfa.freq_wars.internal.logic.ui.contextmenu;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.enumeration.ProcessingModule;
import com.mixfa.freq_wars.api.enumeration.ProcessorLevel;
import com.mixfa.freq_wars.api.enumeration.ResourceConversion;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.enumeration.Technology;
import com.mixfa.freq_wars.internal.logic.industry.ResearchSystem;
import com.mixfa.freq_wars.internal.logic.resource.component.ResourceProcessorComponent;
import com.mixfa.freq_wars.internal.logic.structure.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.ui.CyberTheme;
import imgui.ImGui;
import imgui.type.ImInt;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class SetProcessorConversionMenuTest {
    private static ResearchSystem newResearch() {
        var stock = new CloudStorageSystem(null, null, null) {
            @Override
            public Map<ResourceType, Long> resourcesUnsafe() {
                return Map.of();
            }
        };
        return new ResearchSystem(stock, null);
    }

    @Test
    void scalesAmountsAndFormatsRatesCleanly() {
        assertEquals(10L, ConversionPicker.scaledAmount(10L, ProcessorLevel.LEVEL_1));
        assertEquals(15L, ConversionPicker.scaledAmount(10L, ProcessorLevel.LEVEL_2));
        assertEquals(20L, ConversionPicker.scaledAmount(10L, ProcessorLevel.LEVEL_3));

        assertEquals("10/s", ConversionPicker.formatRate(10L, 60));
        assertEquals("0.5/s", ConversionPicker.formatRate(1L, 120));
        assertEquals("1.25/s", ConversionPicker.formatRate(5L, 240));
        assertEquals("0.05/s", ConversionPicker.formatRate(1L, 1200));

        assertEquals("1s", ConversionPicker.formatCycle(60));
        assertEquals("1.5s", ConversionPicker.formatCycle(90));
        assertEquals("20s", ConversionPicker.formatCycle(1200));
    }

    @Test
    void searchMatchesRecipesByNameInputsOutputsAndModules() {
        assertTrue(ConversionPicker.matchesQuery(ResourceConversion.PARSE_RAW_TRAFFIC, "raw traffic"));
        assertTrue(ConversionPicker.matchesQuery(ResourceConversion.PARSE_RAW_TRAFFIC, "metadata scrap"));
        assertTrue(ConversionPicker.matchesQuery(ResourceConversion.DRAW_WIRE, "hardware_scrap wire"));
        assertTrue(ConversionPicker.matchesQuery(ResourceConversion.COMPILE_SCRIPT, "advanced script"));
        assertTrue(ConversionPicker.matchesQuery(ResourceConversion.STABILIZE_CORE, "quantum core"));
        assertFalse(ConversionPicker.matchesQuery(ResourceConversion.MAKE_RADAR_PULSE, "wire"));
    }

    @Test
    void filtersAndSortsCompatibleUnlockedRecipesFirst() {
        var entity = new Entity();
        var processor = new ResourceProcessorComponent(entity);
        processor.research = newResearch();
        processor.research.grandfather(Technology.LOGIC);
        processor.processingModule = ProcessingModule.BASIC_SYNTHESIS_MODULE;

        List<ResourceConversion> all = ConversionPicker.filteredRecipes(
                processor, "", ConversionPicker.ModuleFilter.ALL, false);
        assertEquals(ResourceConversion.values().length, all.size());

        int lastTier = 0;
        for (var recipe : all) {
            boolean unlocked = ConversionPicker.isUnlocked(processor, recipe);
            int tier = !unlocked ? 2 : (recipe.requiredModule() == processor.processingModule ? 0 : 1);
            assertTrue(tier >= lastTier, "Recipes should be sorted by readiness tier");
            lastTier = tier;
        }

        List<ResourceConversion> currentOnly = ConversionPicker.filteredRecipes(
                processor, "", ConversionPicker.ModuleFilter.CURRENT, true);
        assertFalse(currentOnly.isEmpty());
        for (var recipe : currentOnly) {
            assertEquals(ProcessingModule.BASIC_SYNTHESIS_MODULE, recipe.requiredModule());
            assertTrue(ConversionPicker.isUnlocked(processor, recipe));
        }

        List<ResourceConversion> quantumOnly = ConversionPicker.filteredRecipes(
                processor, "", ConversionPicker.ModuleFilter.QUANTUM, false);
        assertTrue(quantumOnly.contains(ResourceConversion.DECRYPT_IDENTITY));
        assertTrue(quantumOnly.contains(ResourceConversion.STABILIZE_CORE));
        assertEquals(2, quantumOnly.size());
    }

    @Test
    void menuRendersHeadlesslyAcrossFiltersAndLevels() {
        ImGui.createContext();
        CyberTheme.apply();
        try {
            var io = ImGui.getIO();
            io.setIniFilename(null);
            io.setDisplaySize(1280, 720);
            io.setDeltaTime(1f / 60f);
            io.getFonts().getTexDataAsRGBA32(new ImInt(), new ImInt());

            var entity = new Entity();
            var processor = new ResourceProcessorComponent(entity);
            processor.research = newResearch();
            processor.research.grandfather(Technology.LOGIC);
            processor.setLevel(ProcessorLevel.LEVEL_2);
            processor.setResourceConversion(ResourceConversion.PARSE_RAW_TRAFFIC);

            var menu = new SetProcessorConversionMenu(processor);
            assertEquals(ResourceConversion.PARSE_RAW_TRAFFIC, menu.picker().selected());

            for (var filter : ConversionPicker.ModuleFilter.values()) {
                menu.picker().setModuleFilter(filter);
                ImGui.newFrame();
                assertFalse(menu.render());
                ImGui.render();
                assertTrue(ImGui.getDrawData().getTotalVtxCount() > 0);
            }

            var filteredMenu = new SetProcessorConversionMenu(processor);
            filteredMenu.picker().setUnlockedOnly(true);
            filteredMenu.picker().setSearch("wire");
            ImGui.newFrame();
            assertFalse(filteredMenu.render());
            ImGui.render();
            assertTrue(ImGui.getDrawData().getTotalVtxCount() > 0);
            assertEquals(ResourceConversion.DRAW_WIRE, filteredMenu.picker().selected());

            var emptyMenu = new SetProcessorConversionMenu(processor);
            emptyMenu.picker().setSearch("no_such_recipe_xyz");
            ImGui.newFrame();
            assertFalse(emptyMenu.render());
            ImGui.render();
            assertNull(emptyMenu.picker().selected());
        } finally {
            ImGui.destroyContext();
        }
    }
}
