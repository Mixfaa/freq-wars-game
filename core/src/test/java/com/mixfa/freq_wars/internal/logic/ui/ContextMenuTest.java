package com.mixfa.freq_wars.internal.logic.ui;

import imgui.ImGui;
import imgui.type.ImInt;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static com.mixfa.freq_wars.internal.logic.ui.UIRenderingSystem.matchesSearch;
import static org.junit.jupiter.api.Assertions.*;

class ContextMenuTest {
    @Test
    void searchMatchesAllTermsAcrossCaptionsAndKeywords() {
        assertTrue(matchesSearch("Power / electricity", "solar array battery bank", " SOLAR    power "));
        assertTrue(matchesSearch("Technology tree / research", "", "research"));
        assertTrue(matchesSearch("Project Ascension / districts", "", "ascen"));
        assertTrue(matchesSearch("Add miner", "", "  "));
        assertFalse(matchesSearch("Delete", "", "no match"));
        assertFalse(matchesSearch("Install module", "", "install battery"));
    }

    @Test
    void leftClickingOptionRunsActionAndClosesMenu() {
        ImGui.createContext();
        try {
            var io = ImGui.getIO();
            io.setIniFilename(null);
            io.setDisplaySize(1024, 768);
            io.setDeltaTime(1f / 60f);
            io.getFonts().getTexDataAsRGBA32(new ImInt(), new ImInt());

            var firstCount = new AtomicInteger();
            var secondCount = new AtomicInteger();
            var palette = new CommandPaletteMenu(null, null, null, null, null, null, null);
            palette.openOptions(List.of(
                new CommandPaletteMenu.Option("Actions", "First action", "", null, firstCount::incrementAndGet),
                new CommandPaletteMenu.Option("Actions", "Second action", "", null, secondCount::incrementAndGet)
            ));

            // Frame 1: menu opens and focuses the search input.
            io.addMousePosEvent(50, 50);
            ImGui.newFrame();
            palette.renderMenu(0, 0, 100, 100, 1024, 768);
            ImGui.render();
            assertTrue(palette.isOpened());

            // Frame 2: hover over the second selectable option (window at x=105, y=100; search + separator + first row).
            float clickX = 160;
            float clickY = 182;
            io.addMousePosEvent(clickX, clickY);
            ImGui.newFrame();
            palette.renderMenu(0, 0, 100, 100, 1024, 768);
            ImGui.render();
            assertTrue(palette.isOpened());

            // Frame 3: left mouse button press on the second option.
            io.addMouseButtonEvent(0, true);
            ImGui.newFrame();
            palette.renderMenu(0, 0, 100, 100, 1024, 768);
            ImGui.render();

            // Frame 4: left mouse button release on the second option triggers its action.
            io.addMouseButtonEvent(0, false);
            ImGui.newFrame();
            palette.renderMenu(0, 0, 100, 100, 1024, 768);
            ImGui.render();

            assertEquals(0, firstCount.get());
            assertEquals(1, secondCount.get());
            assertFalse(palette.isOpened());
        } finally {
            ImGui.destroyContext();
        }
    }

    @Test
    void leftClickingSearchBoxKeepsMenuOpenAndClickingOptionStillWorks() {
        ImGui.createContext();
        try {
            var io = ImGui.getIO();
            io.setIniFilename(null);
            io.setDisplaySize(1024, 768);
            io.setDeltaTime(1f / 60f);
            io.getFonts().getTexDataAsRGBA32(new ImInt(), new ImInt());

            var count = new AtomicInteger();
            var palette = new CommandPaletteMenu(null, null, null, null, null, null, null);
            palette.openOptions(List.of(
                new CommandPaletteMenu.Option("Actions", "First action", "", null, count::incrementAndGet)
            ));

            // Frame 1: open
            io.addMousePosEvent(160, 118);
            ImGui.newFrame();
            palette.renderMenu(0, 0, 100, 100, 1024, 768);
            ImGui.render();

            // Click inside search input
            io.addMouseButtonEvent(0, true);
            ImGui.newFrame();
            palette.renderMenu(0, 0, 100, 100, 1024, 768);
            ImGui.render();
            io.addMouseButtonEvent(0, false);
            ImGui.newFrame();
            palette.renderMenu(0, 0, 100, 100, 1024, 768);
            ImGui.render();
            assertTrue(palette.isOpened());
            assertEquals(0, count.get());

            // Now move to first option and click it
            io.addMousePosEvent(160, 162);
            io.addMouseButtonEvent(0, true);
            ImGui.newFrame();
            palette.renderMenu(0, 0, 100, 100, 1024, 768);
            ImGui.render();
            io.addMouseButtonEvent(0, false);
            ImGui.newFrame();
            palette.renderMenu(0, 0, 100, 100, 1024, 768);
            ImGui.render();

            assertEquals(1, count.get());
            assertFalse(palette.isOpened());
        } finally {
            ImGui.destroyContext();
        }
    }

    @Test
    void leftClickingOutsideMenuClosesItWithoutRunningAction() {
        ImGui.createContext();
        try {
            var io = ImGui.getIO();
            io.setIniFilename(null);
            io.setDisplaySize(1024, 768);
            io.setDeltaTime(1f / 60f);
            io.getFonts().getTexDataAsRGBA32(new ImInt(), new ImInt());

            var count = new AtomicInteger();
            var palette = new CommandPaletteMenu(null, null, null, null, null, null, null);
            palette.openOptions(List.of(
                new CommandPaletteMenu.Option("Actions", "Only action", "", null, count::incrementAndGet)
            ));

            // Frame 1: menu opens.
            io.addMousePosEvent(900, 700);
            ImGui.newFrame();
            palette.renderMenu(0, 0, 100, 100, 1024, 768);
            ImGui.render();
            assertTrue(palette.isOpened());

            // Frame 2: left click outside menu window closes it.
            io.addMouseButtonEvent(0, true);
            ImGui.newFrame();
            palette.renderMenu(0, 0, 100, 100, 1024, 768);
            ImGui.render();

            assertEquals(0, count.get());
            assertFalse(palette.isOpened());
        } finally {
            ImGui.destroyContext();
        }
    }
}
