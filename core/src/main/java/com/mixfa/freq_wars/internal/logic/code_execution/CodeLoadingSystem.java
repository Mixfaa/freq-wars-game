package com.mixfa.freq_wars.internal.logic.code_execution;

import com.mixfa.freq_wars.internal.logic.core.LogicEntitySystem;
import com.mixfa.freq_wars.internal.utils.Utils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class CodeLoadingSystem extends LogicEntitySystem {
    private final CodeExecutionSystem codeExecutionSystem;
    private final Path srcDir;
    private volatile boolean needsReload = false;

    public CodeLoadingSystem(CodeExecutionSystem codeExecutionSystem) {
        Utils.createCodeStructure();
        this.codeExecutionSystem = codeExecutionSystem;
        this.srcDir = Path.of("./Code");

        reloadProject();
        startWatching();
    }

    // Вызывай этот метод в основном игровом цикле (Main Thread)
    @Override
    public void update(float deltaTime) {
        if (needsReload) {
            needsReload = false;
            reloadProject();
        }
    }

    public void startWatching() {
        Thread watcherThread = new Thread(() -> {
            try (WatchService watchService = FileSystems.getDefault().newWatchService()) {
                registerRecursive(srcDir, watchService);

                long lastCompileTime = 0;

                while (true) {
                    WatchKey key = watchService.take();
                    for (WatchEvent<?> event : key.pollEvents()) {
                        // Если создана новая папка — регистрируем ее
                        Path changedPath = (Path) event.context();
                        if (event.kind() == StandardWatchEventKinds.ENTRY_CREATE) {
                            Path fullPath = srcDir.resolve(changedPath);
                            if (Files.isDirectory(fullPath)) {
                                registerRecursive(fullPath, watchService);
                            }
                        }

                        long currentTime = System.currentTimeMillis();
                        if (currentTime - lastCompileTime > 1000) {
                            lastCompileTime = currentTime;
                            needsReload = true; // Безопасно передаем сигнал в Main Thread
                        }
                    }
                    if (!key.reset()) break;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        watcherThread.setDaemon(true);
        watcherThread.setName("FreqWars-FileWatcher");
        watcherThread.start();
    }

    private void registerRecursive(Path start, WatchService watchService) throws IOException {
        Files.walkFileTree(start, new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) throws IOException {
                dir.register(watchService, StandardWatchEventKinds.ENTRY_MODIFY, StandardWatchEventKinds.ENTRY_CREATE);
                return FileVisitResult.CONTINUE;
            }
        });
    }

    public void reloadProject() {
        try (Stream<Path> paths = Files.walk(srcDir)) {
            List<String> sources = new ArrayList<>();

            paths.filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".java"))
                    .forEach(p -> {
                        try {
                            var data = Files.readAllBytes(p);
                            sources.add(new String(data, StandardCharsets.UTF_8));
                            System.out.println("Code loaded: " + p.getFileName());
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    });

            if (!sources.isEmpty()) {
                // Если скомпилировать надо все разом:
                // codeExecutionSystem.runCode(sources);
                // Заглушка под твою текущую реализацию:
                for (String src : sources) {
                    codeExecutionSystem.runCode(src);
                }
                System.out.println("Project successfully reloaded!");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}