package com.mixfa.freq_wars.internal.logic.ui;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NetworkEditManipulationMenuTest {
    @Test
    void formatsCandidateLabelWithAndWithoutSharingSuffix() {
        var sb = new StringBuilder();
        int plainLen = NetworkEditManipulationMenu.formatSettingsCandidateLabel(
            sb, "Alpha", "Miner", 12, -5, 42, false);
        assertEquals("Alpha  ·  Miner  (12, -5)  #42", sb.toString());
        assertEquals(sb.length(), plainLen);

        int sharedLen = NetworkEditManipulationMenu.formatSettingsCandidateLabel(
            sb, "Alpha", "Miner", 12, -5, 42, true);
        assertEquals("Alpha  ·  Miner  (12, -5)  #42  (already sharing)", sb.toString());
        assertEquals("Alpha  ·  Miner  (12, -5)  #42".length(), sharedLen);
    }

    @Test
    void matchesSearchAcrossNameTypeLocationAndIdWithoutMatchingSuffix() {
        var sb = new StringBuilder();
        int searchableLen = NetworkEditManipulationMenu.formatSettingsCandidateLabel(
            sb, "North Ore", "Miner", 12, 34, 7, true);
        String rowLabel = sb.toString();

        assertTrue(NetworkEditManipulationMenu.matchesSearch(rowLabel, searchableLen, ""));
        assertTrue(NetworkEditManipulationMenu.matchesSearch(rowLabel, searchableLen, "   "));
        assertTrue(NetworkEditManipulationMenu.matchesSearch(rowLabel, searchableLen, "north"));
        assertTrue(NetworkEditManipulationMenu.matchesSearch(rowLabel, searchableLen, "MINER"));
        assertTrue(NetworkEditManipulationMenu.matchesSearch(rowLabel, searchableLen, "(12, 34)"));
        assertTrue(NetworkEditManipulationMenu.matchesSearch(rowLabel, searchableLen, "12, 34"));
        assertTrue(NetworkEditManipulationMenu.matchesSearch(rowLabel, searchableLen, "7"));
        assertTrue(NetworkEditManipulationMenu.matchesSearch(rowLabel, searchableLen, "#7"));
        assertTrue(NetworkEditManipulationMenu.matchesSearch(rowLabel, searchableLen, "north miner 7"));

        assertFalse(NetworkEditManipulationMenu.matchesSearch(rowLabel, searchableLen, "already"));
        assertFalse(NetworkEditManipulationMenu.matchesSearch(rowLabel, searchableLen, "sharing"));
        assertFalse(NetworkEditManipulationMenu.matchesSearch(rowLabel, searchableLen, "processor"));
        assertFalse(NetworkEditManipulationMenu.matchesSearch(rowLabel, searchableLen, "north processor"));
    }
}
