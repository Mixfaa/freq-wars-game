package com.mixfa.freq_wars.internal.logic.ui;

import org.junit.jupiter.api.Test;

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
}
