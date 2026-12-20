package com.mixfa.freq_wars.internal.logic.serialization;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class SaveFilesTest {
    @Test
    void failedOverwriteKeepsPreviousSaveAndCleansTempFile(@TempDir Path dir) throws Exception {
        Path target = Files.writeString(dir.resolve("game"), "original");
        assertThrows(IllegalStateException.class, () -> SaveFiles.write(target, stream -> {
            var output = new com.esotericsoftware.kryo.io.Output(stream);
            output.writeInt(123);
            output.flush();
            throw new IllegalStateException("Failed component");
        }));
        assertEquals("original", Files.readString(target));
        try (var files = Files.list(dir)) {
            assertEquals(1, files.count());
        }
        SaveFiles.write(target, stream -> {
            var output = new com.esotericsoftware.kryo.io.Output(stream);
            output.writeInt(123);
            output.flush();
        });
        assertEquals(4, Files.size(target));
    }

    @Test
    void rejectsDuplicateAndMissingReferencesAndAllowsRetry() {
        var pending = new SerializationSupport();
        var entity = new Entity();
        entity.flags = Flags.setId(Flags.SERIALIZABLE, 7);
        try {
            pending.addEntity(entity);
            assertSame(entity, pending.findById(7));
            assertThrows(IllegalArgumentException.class, () -> pending.addEntity(entity));
            pending.clearPendingEntities();
            assertThrows(IllegalArgumentException.class, () -> pending.findById(7));
            pending.addEntity(entity);
        } finally {
            pending.clearPendingEntities();
        }
    }
}
