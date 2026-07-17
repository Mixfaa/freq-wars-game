package com.mixfa.freq_wars.internal.logic.code_execution;

import com.mixfa.freq_wars.internal.logic.core.LogicEntitySystem;
import com.mixfa.freq_wars.internal.utils.Utils;

import java.nio.file.*;
import java.util.stream.Stream;

public class CodeLoadingSystem extends LogicEntitySystem {
    private final CodeExecutionSystem codeExecutionSystem;
    private final Path srcDir;

    public CodeLoadingSystem(CodeExecutionSystem codeExecutionSystem) {
        Utils.createCodeStructure();
        this.codeExecutionSystem = codeExecutionSystem;

        srcDir = Path.of("./Code");
        try {
        } catch (Exception e) {
            e.printStackTrace();
        }

        reloadProject();
        startWatching();
    }


    public void startWatching() {
        Thread watcherThread = new Thread(() -> {
            try (WatchService watchService = FileSystems.getDefault().newWatchService()) {
                srcDir.register(watchService, StandardWatchEventKinds.ENTRY_MODIFY, StandardWatchEventKinds.ENTRY_CREATE);

                long lastCompileTime = 0;

                while (true) {
                    WatchKey key = watchService.take();
                    for (WatchEvent<?> _ : key.pollEvents()) {
                        long currentTime = System.currentTimeMillis();
                        if (currentTime - lastCompileTime > 1000) {
                            lastCompileTime = currentTime;
                            reloadProject();
                        }
                    }
                    if (!key.reset()) break;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        watcherThread.setDaemon(true);
        watcherThread.start();
    }

    public void reloadProject() {
        try {
            System.out.println("Project building...");

            try (Stream<Path> paths = Files.walk(srcDir)) {
                paths.filter(Files::isRegularFile)
                        .filter(p -> p.toString().endsWith(".java"))
                        .forEach(p -> {
                            try {
                                var data = Files.readAllBytes(p);
                                codeExecutionSystem.runCode(new String(data));
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        });
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
