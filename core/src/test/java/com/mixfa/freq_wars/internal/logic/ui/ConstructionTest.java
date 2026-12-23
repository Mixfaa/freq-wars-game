package com.mixfa.freq_wars.internal.logic.ui;

import com.mixfa.freq_wars.internal.logic.core.StructureDefinition;

import com.mixfa.freq_wars.api.enumeration.Technology;
import com.mixfa.freq_wars.internal.logic.objectives.Objective;
import org.junit.jupiter.api.Test;

import static com.mixfa.freq_wars.api.enumeration.ResourceType.*;
import static org.junit.jupiter.api.Assertions.*;

class ConstructionTest {
    @Test
    void energySearchFindsIndividualEquipmentAndCorrectResearch() {
        assertEquals(Technology.SOLAR, StructureDefinition.SOLAR.research);
        assertEquals(Technology.STORAGE, StructureDefinition.BATTERY.research);
        assertEquals(Technology.FUSION, StructureDefinition.FUSION.research);
        for (var item : StructureDefinition.BUILDABLE) {
            assertFalse(item.price.getCosts().isEmpty());
            for (var query : new String[]{"generator", "energy", "power", "electricity"}) {
                assertEquals(item.category == StructureDefinition.Category.ENERGY,
                        UIRenderingSystem.matchesSearch(Construction.caption(item), Construction.keywords(item), query));
            }
        }
    }

    @Test
    void guideIncludesConstructionAndOnlyUnpaidResearch() {
        var wire = new Objective.Stock(StructureDefinition.SOLAR, WIRE, "", "");
        var plates = new Objective.Stock(StructureDefinition.SOLAR, PLATE, "", "");
        assertEquals(69, wire.target(0));
        assertEquals(42, plates.target(0));
        assertEquals(54, wire.target(5));
        assertEquals(32, plates.target(5));
        assertEquals(24, wire.target(Technology.SOLAR.seconds));
        assertEquals(12, plates.target(Technology.SOLAR.seconds));
    }
}
