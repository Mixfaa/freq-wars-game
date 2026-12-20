package com.mixfa.freq_wars.internal.logic.code_execution;

import jdk.jshell.JShell;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import static org.junit.jupiter.api.Assertions.*;

class CodeExecutionSystemTest {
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
