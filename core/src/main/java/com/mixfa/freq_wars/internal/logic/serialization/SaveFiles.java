package com.mixfa.freq_wars.internal.logic.serialization;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.function.Consumer;

final class SaveFiles {
    private SaveFiles() {}

    static void write(Path target, Consumer<OutputStream> serialize) throws IOException {
        Path temp = Files.createTempFile(target.toAbsolutePath().getParent(), ".save-", ".tmp");
        try {
            try (var stream = Files.newOutputStream(temp)) {
                serialize.accept(stream);
            }
            Files.move(temp, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temp);
        }
    }
}
