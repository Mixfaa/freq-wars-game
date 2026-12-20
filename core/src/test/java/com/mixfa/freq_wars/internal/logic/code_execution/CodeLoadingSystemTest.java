package com.mixfa.freq_wars.internal.logic.code_execution;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class CodeLoadingSystemTest {
    @Test
    void refreshesApiWithoutOverwritingEditorSettings(@TempDir Path root) throws Exception {
        Path project = CodeLoadingSystem.projectDirectory(root);
        CodeLoadingSystem.prepareProject(project, null);
        assertTrue(Files.isSameFile(project, CodeLoadingSystem.projectDirectory(root)));
        assertTrue(Files.isDirectory(project.resolve("src/main/java")));
        Path settings = project.resolve(".vscode/settings.json");
        Files.writeString(settings, "custom settings");
        byte[] api = {1, 2, 3};
        CodeLoadingSystem.prepareProject(project, new ByteArrayInputStream(api));
        assertEquals("custom settings", Files.readString(settings));
        assertArrayEquals(api, Files.readAllBytes(project.resolve("lib/game-api.jar")));
    }

    @Test
    void reusesLegacyProject(@TempDir Path root) throws Exception {
        Path legacy = Files.createDirectory(root.resolve("Code"));
        assertEquals(legacy, CodeLoadingSystem.projectDirectory(root));
    }
}
