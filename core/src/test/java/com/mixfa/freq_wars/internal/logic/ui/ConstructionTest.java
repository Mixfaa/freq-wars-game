package com.mixfa.freq_wars.internal.logic.ui;

import com.mixfa.freq_wars.internal.logic.core.StructureDefinition;

import com.mixfa.freq_wars.api.enumeration.Technology;
import org.junit.jupiter.api.Test;

import static com.mixfa.freq_wars.api.enumeration.ResourceType.*;
import static com.mixfa.freq_wars.internal.logic.objectives.Objectives.requiredStock;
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
        assertEquals(69, requiredStock(StructureDefinition.SOLAR, WIRE, 0));
        assertEquals(42, requiredStock(StructureDefinition.SOLAR, PLATE, 0));
        assertEquals(54, requiredStock(StructureDefinition.SOLAR, WIRE, 5));
        assertEquals(32, requiredStock(StructureDefinition.SOLAR, PLATE, 5));
        assertEquals(24, requiredStock(StructureDefinition.SOLAR, WIRE, Technology.SOLAR.seconds));
        assertEquals(12, requiredStock(StructureDefinition.SOLAR, PLATE, Technology.SOLAR.seconds));
    }
}
