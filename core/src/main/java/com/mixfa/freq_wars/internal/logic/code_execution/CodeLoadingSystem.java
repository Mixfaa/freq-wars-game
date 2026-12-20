package com.mixfa.freq_wars.internal.logic.code_execution;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

import static java.nio.file.StandardWatchEventKinds.*;

public class CodeLoadingSystem {
    private final CodeExecutionSystem codeExecutionSystem;
    private final Path srcDir;
    private Thread watcherThread;
    private final AtomicLong reloadAt = new AtomicLong();
    private static final long QUIET_PERIOD = TimeUnit.MILLISECONDS.toNanos(250);

    public CodeLoadingSystem(CodeExecutionSystem codeExecutionSystem) {
        this.codeExecutionSystem = codeExecutionSystem;
        this.srcDir = projectDirectory(Path.of("."));
        try (var api = getClass().getResourceAsStream("/player-env/game-api.jar")) {
            prepareProject(srcDir, api);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    static Path projectDirectory(Path root) {
        // Keep existing projects on case-sensitive filesystems.
        Path legacy = root.resolve("Code");
        return Files.isDirectory(legacy) ? legacy : root.resolve("code");
    }

    static void prepareProject(Path project, InputStream api) throws IOException {
        Files.createDirectories(project.resolve("src/main/java"));
        Files.createDirectories(project.resolve("lib"));
        Files.createDirectories(project.resolve(".vscode"));
        Path settings = project.resolve(".vscode/settings.json");
        if (Files.notExists(settings)) {
            Files.writeString(settings, """
                    {
                        "java.project.referencedLibraries": ["lib/**/*.jar"],
                        "java.project.sourcePaths": ["src/main/java"]
                    }
                    """, StandardOpenOption.CREATE_NEW);
        }
        if (api != null)
            Files.copy(api, project.resolve("lib/game-api.jar"), StandardCopyOption.REPLACE_EXISTING);
    }

    public void reloadIfRequired() {
        long deadline = reloadAt.get();
        if (deadline != 0 && System.nanoTime() - deadline >= 0 && reloadAt.compareAndSet(deadline, 0))
            reloadProject();
    }

    public void startWatching() {
        watcherThread = new Thread(() -> {
            try (WatchService watchService = FileSystems.getDefault().newWatchService()) {
                registerRecursive(srcDir, watchService);

                while (true) {
                    WatchKey key = watchService.take();
                    Path directory = (Path) key.watchable();
                    for (var event : key.pollEvents()) {
                        if (event.kind() == ENTRY_CREATE) {
                            Path created = directory.resolve((Path) event.context());
                            if (Files.isDirectory(created, LinkOption.NOFOLLOW_LINKS)) {
                                try {
                                    registerRecursive(created, watchService);
                                } catch (NoSuchFileException ignored) {
                                    // The editor already removed its temporary directory.
                                }
                            }
                        }
                        reloadAt.set(System.nanoTime() + QUIET_PERIOD);
                    }
                    if (!key.reset() && directory.equals(srcDir)) break;
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
        watcherThread.setDaemon(true);
        watcherThread.setName("FreqWars-FileWatcher");
        watcherThread.start();
    }

    public void dispose() {
        if (watcherThread != null) watcherThread.interrupt();
    }

    private void registerRecursive(Path start, WatchService watchService) throws IOException {
        Files.walkFileTree(start, new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) throws IOException {
                dir.register(watchService, ENTRY_MODIFY, ENTRY_CREATE, ENTRY_DELETE);
                return FileVisitResult.CONTINUE;
            }
        });
    }

    public void reloadProject() {
        var sources = new ArrayList<String>();
        try (var paths = Files.walk(srcDir)) {
            var files = paths.filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith(".java"))
                    .sorted()
                    .toList();
            for (Path file : files) sources.add(Files.readString(file));
        } catch (IOException e) {
            e.printStackTrace();
            return;
        }

        try {
            for (String source : sources) codeExecutionSystem.runCode(source);
        } catch (RuntimeException e) {
            e.printStackTrace();
        }
    }
}
