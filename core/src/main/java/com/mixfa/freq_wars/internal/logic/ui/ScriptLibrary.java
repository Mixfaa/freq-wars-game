package com.mixfa.freq_wars.internal.logic.ui;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;

import static java.nio.file.LinkOption.NOFOLLOW_LINKS;
import static java.nio.file.StandardCopyOption.ATOMIC_MOVE;
import static java.nio.file.StandardCopyOption.REPLACE_EXISTING;
import static java.nio.file.StandardOpenOption.CREATE_NEW;
import static java.nio.file.StandardOpenOption.WRITE;

record ScriptLibrary(Path directory) {
    private static final Pattern FILE_NAME = Pattern.compile(
            "[\\p{L}\\p{N}_-][\\p{L}\\p{M}\\p{N} _.-]{0,63}\\.java", Pattern.CASE_INSENSITIVE);

    List<String> list() throws IOException {
        Files.createDirectories(directory);
        try (var files = Files.list(directory)) {
            return files.filter(file -> Files.isRegularFile(file, NOFOLLOW_LINKS))
                    .map(file -> file.getFileName().toString())
                    .filter(name -> FILE_NAME.matcher(name).matches())
                    .sorted(String.CASE_INSENSITIVE_ORDER.thenComparing(String::compareTo))
                    .toList();
        }
    }

    String create(String name, String source) throws IOException {
        name = name.strip();
        int extension = name.length() - ".java".length();
        if (extension >= 0 && name.regionMatches(true, extension, ".java", 0, ".java".length()))
            name = name.substring(0, extension).stripTrailing();
        Files.createDirectories(directory);
        if (!name.isEmpty()) return createFile(name + ".java", source);
        for (int number = 1; ; number++) {
            String untitled = number == 1 ? "Untitled.java" : "Untitled " + number + ".java";
            try {
                return createFile(untitled, source);
            } catch (FileAlreadyExistsException ignored) {
                // Try the next available name without overwriting an existing script.
            }
        }
    }

    private String createFile(String name, String source) throws IOException {
        Files.writeString(path(name), source, CREATE_NEW, WRITE);
        return name;
    }

    String read(String name) throws IOException {
        Path file = path(name);
        if (!Files.isRegularFile(file, NOFOLLOW_LINKS)) throw new IOException("Script is missing: " + name);
        return Files.readString(file);
    }

    void save(String name, String source) throws IOException {
        Path target = path(name);
        Path temp = Files.createTempFile(directory, ".draft-", ".tmp");
        try {
            Files.writeString(temp, source);
            try {
                Files.move(temp, target, ATOMIC_MOVE, REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, target, REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    void delete(String name) throws IOException {
        Path target = path(name);
        if (!Files.isRegularFile(target, NOFOLLOW_LINKS)) throw new IOException("Script is missing: " + name);
        Files.delete(target);
    }

    String rename(String oldName, String newName) throws IOException {
        Path source = path(oldName);
        if (!Files.isRegularFile(source, NOFOLLOW_LINKS)) throw new IOException("Script is missing: " + oldName);
        String normalized = normalizeName(newName);
        if (normalized.isEmpty()) throw new IllegalArgumentException("Enter a new script name.");
        String targetName = normalized + ".java";
        Path target = path(targetName);
        if (target.equals(source)) return oldName;
        if (Files.exists(target, NOFOLLOW_LINKS)) throw new FileAlreadyExistsException(targetName);
        Files.move(source, target);
        return targetName;
    }

    private static String normalizeName(String name) {
        name = name.strip();
        int extension = name.length() - ".java".length();
        if (extension >= 0 && name.regionMatches(true, extension, ".java", 0, ".java".length()))
            name = name.substring(0, extension).stripTrailing();
        return name;
    }

    private Path path(String name) {
        if (!FILE_NAME.matcher(name).matches())
            throw new IllegalArgumentException("Use up to 64 letters, digits, spaces, periods, hyphens or underscores. Start with a letter, digit, hyphen or underscore.");
        return directory.resolve(name);
    }
}
