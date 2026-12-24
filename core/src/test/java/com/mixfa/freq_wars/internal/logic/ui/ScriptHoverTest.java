package com.mixfa.freq_wars.internal.logic.ui;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ScriptHoverTest {
    @Test
    void resolvesIdentifierColumnsAcrossTabsAndIgnoresPunctuation() {
        String line = "\tgame.canPlaceStructure(1, 2)";
        assertEquals(line.indexOf('('), ScriptHover.identifierEnd(line, 12, 4));
        assertEquals(-1, ScriptHover.identifierEnd(line, 8, 4));
        assertEquals(-1, ScriptHover.identifierEnd(line, 2, 4));
        assertEquals(-1, ScriptHover.identifierEnd(line, 200, 4));
    }

    @Test
    void queriesAfterTheCallOpenerAndKeepsFieldPositions() {
        String call = "game.canPlaceStructure \n(1, 2)";
        assertEquals(call.indexOf('(') + 1, ScriptHover.documentationPosition(call, call.indexOf(' ')));
        assertEquals(10, ScriptHover.documentationPosition("System.out.println()", 10));
    }

    @Test
    void displaysJavadocLinksAndCodeAsReadableText() {
        assertEquals("Returns x < y & true.\nSee the game API.", ScriptHover.displayText(
                "Returns {@code x < y} &amp; true.<p>See {@link Game the game API}."));
    }
}
