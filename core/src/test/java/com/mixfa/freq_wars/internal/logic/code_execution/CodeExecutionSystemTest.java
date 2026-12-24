package com.mixfa.freq_wars.internal.logic.code_execution;

import com.mixfa.freq_wars.api.core.Game;
import jdk.jshell.JShell;
import org.junit.jupiter.api.Test;
import java.nio.file.Path;
import java.util.ArrayList;
import static org.junit.jupiter.api.Assertions.*;

class CodeExecutionSystemTest {
    @Test
    void resolvesGameApiJavadocFromBundledSources() throws Exception {
        try (var shell = new HotSwapExecutionControl.Provider().openShell()) {
            shell.addToClasspath(Path.of(Game.class.getProtectionDomain().getCodeSource().getLocation().toURI()).toString());
            String call = "((com.mixfa.freq_wars.api.core.Game) null).canPlaceStructure(";
            var docs = shell.sourceCodeAnalysis().documentation(call, call.length(), true);

            assertEquals(1, docs.size());
            assertTrue(docs.getFirst().signature().contains("canPlaceStructure(int x, int y)"));
            assertNotNull(docs.getFirst().javadoc());
            assertTrue(docs.getFirst().javadoc().contains("Checks terrain and occupancy"));
        }
    }

    @Test
    void completionFindsTheMemberPrefixWithoutRunningTheDraft() {
        try (var shell = JShell.builder().executionEngine("local").build()) {
            shell.eval("var words = java.util.List.of(\"one\");");
            String code = "int draft = 2;\nwords.si";

            var result = CodeExecutionSystem.complete(shell.sourceCodeAnalysis(), code, code.length());

            assertEquals(code.lastIndexOf("si"), result.anchor());
            assertTrue(result.suggestions().contains("size()"));
            assertFalse(shell.variables().anyMatch(variable -> variable.name().equals("draft")));
        }
    }

    @Test
    void incompleteInputStopsAndNextCommandStillWorks() {
        var errors = new ArrayList<String>();
        try (var shell = JShell.builder().executionEngine("local").build()) {
            CodeExecutionSystem.evaluate(shell, "int a = 1; int b = 2; class C {", events -> {}, errors::add);
            assertEquals(1, errors.size());
            CodeExecutionSystem.evaluate(shell, "a+b", events -> assertEquals("3", events.getFirst().value()), errors::add);
            assertEquals(1, errors.size());
        }
    }
}
