package com.mixfa.freq_wars.internal.logic.ui;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ScriptLibraryTest {
    @Test
    void createsUntitledScriptsAndAcceptsDescriptiveNames(@TempDir Path root) throws Exception {
        var library = new ScriptLibrary(root);
        assertEquals("Untitled.java", library.create("", "one"));
        assertEquals("Untitled 2.java", library.create("  ", "two"));
        assertEquals("2 café plan-v1.java", library.create(" 2 café plan-v1.JAVA ", "three"));
        assertEquals(List.of("2 café plan-v1.java", "Untitled 2.java", "Untitled.java"), library.list());
        assertEquals("one", library.read("Untitled.java"));
    }

    @Test
    void reopensSavedSourcesAndPreservesAnExistingFileOnNameCollision(@TempDir Path root) throws Exception {
        var directory = root.resolve("scripts");
        var library = new ScriptLibrary(directory);
        String name = library.create("Routing", "// first draft\n");
        String edited = "logger.println(\"café\");\n";
        library.save(name, edited);
        library.create("Build.java", "");
        Files.writeString(directory.resolve(".draft-leftover.tmp"), "unfinished write");

        var reopened = new ScriptLibrary(directory);
        assertEquals(List.of("Build.java", "Routing.java"), reopened.list());
        assertThrows(FileAlreadyExistsException.class, () -> reopened.create("Routing.java", ""));
        assertThrows(IllegalArgumentException.class, () -> reopened.create("../Outside.java", ""));
        assertEquals(edited, reopened.read(name));
    }
}
