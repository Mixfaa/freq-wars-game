package com.mixfa.freq_wars.internal.logic.ui;

import com.mixfa.freq_wars.internal.logic.events.GameEvents;
import com.mixfa.freq_wars.internal.logic.events.GameEvent;

import com.mixfa.freq_wars.api.core.GameConstants;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.internal.logic.industry.ProductionStats;
import com.mixfa.freq_wars.internal.logic.inventory.CloudStorageSystem;
import imgui.ImGui;
import imgui.type.ImInt;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static com.mixfa.freq_wars.api.enumeration.ResourceType.*;
import static org.junit.jupiter.api.Assertions.*;

class ProductionPanelTest {
    private final GameEvents events = new GameEvents();
    private final ProductionStats stats = new ProductionStats(events);

    ProductionPanelTest() {
        new com.badlogic.ashley.core.Engine().addSystem(stats);
    }

    private void seconds(int count) {
        for (int i = 0; i < count * GameConstants.TICKS_PER_SECOND; i++) stats.update(0);
    }

    @Test
    void ratesUseOnlyCompleteSimulationSecondsAndExpireAfterAMinute() {
        events.publish(new GameEvent.Produced(1, WIRE, 8));
        events.publish(new GameEvent.Spent(1, HARDWARE_SCRAP, 4));
        assertEquals(0, stats.madePerMinute(WIRE));
        seconds(1);
        assertEquals(480, stats.madePerMinute(WIRE));
        assertEquals(240, stats.spentPerMinute(HARDWARE_SCRAP));
        seconds(59);
        assertEquals(8, stats.madePerMinute(WIRE));
        events.publish(new GameEvent.Produced(1, WIRE, 16));
        seconds(1);
        assertEquals(16, stats.madePerMinute(WIRE));
        assertEquals(0, stats.spentPerMinute(HARDWARE_SCRAP));
        stats.initialize(1);
        seconds(60);
        assertEquals(0, stats.madePerMinute(WIRE));
    }

    @Test
    void resourceTableRendersWithPositiveNegativeAndIdleRows() {
        var stock = new CloudStorageSystem(null, null, null) {
            @Override public Map<ResourceType, Long> resourcesUnsafe() { return Map.of(WIRE, 8L); }
        };
        events.publish(new GameEvent.Produced(1, WIRE, 8));
        events.publish(new GameEvent.Spent(1, HARDWARE_SCRAP, 4));
        seconds(1);
        ImGui.createContext();
        try {
            var io = ImGui.getIO();
            io.setIniFilename(null);
            io.setDisplaySize(1024, 768);
            io.getFonts().getTexDataAsRGBA32(new ImInt(), new ImInt());
            ImGui.newFrame();
            ImGui.setNextWindowSize(760, 550);
            ImGui.begin("Stats");
            ProductionPanel.resources(stats, stock);
            ImGui.end();
            ImGui.render();
            assertTrue(ImGui.getDrawData().getTotalVtxCount() > 0);
        } finally {
            ImGui.destroyContext();
        }
    }
}
