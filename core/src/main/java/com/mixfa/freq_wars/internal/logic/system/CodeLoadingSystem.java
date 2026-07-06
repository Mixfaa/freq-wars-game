package com.mixfa.freq_wars.internal.logic.system;

import com.badlogic.ashley.core.EntitySystem;
import com.mixfa.freq_wars.internal.utils.Utils;

import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;
import java.io.File;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class CodeLoadingSystem extends EntitySystem {
    private final Path srcDir;
    private final Path outDir;
    private final JavaCompiler compiler;
    private final CodeExecutionSystem codeExecutionSystem;

    private static final List<File> javaFiles = new ArrayList<>();
    private final List<String> options;

    public CodeLoadingSystem(CodeExecutionSystem codeExecutionSystem) {
        Utils.createCodeStructure();
        this.codeExecutionSystem = codeExecutionSystem;
        this.srcDir = Paths.get("./Code/src/main/java");
        this.outDir = Paths.get("Code/out");
        this.compiler = ToolProvider.getSystemJavaCompiler();

        this.options = List.of("-d", outDir.toString(), "--release", "26", "--enable-preview");
        try {
            Files.createDirectories(srcDir);
            Files.createDirectories(outDir);
        } catch (Exception e) {
            e.printStackTrace();
        }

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

            // 1. Ищем все .java файлы в проекте (включая подпапки/пакеты)
            javaFiles.clear();
            StringBuilder builder = new StringBuilder();
            try (Stream<Path> paths = Files.walk(srcDir)) {
                paths.filter(Files::isRegularFile)
                        .filter(p -> p.toString().endsWith(".java"))
                        .forEach(p -> {
                            try {
                                var data = Files.readAllBytes(p);
                                builder.append("\n");
                                builder.append(new String(data));
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        });

                codeExecutionSystem.reloadClasses(builder.toString());
            }
//
//            if (javaFiles.isEmpty()) return;
//
//
//            // 2. Компилируем всё разом (Batch compilation)
//            StandardJavaFileManager fileManager = compiler.getStandardFileManager(null, null, null);
//            Iterable<? extends JavaFileObject> compilationUnits = fileManager.getJavaFileObjectsFromFiles(javaFiles);
//
//            JavaCompiler.CompilationTask task = compiler.getTask(null, fileManager, null, options, null, compilationUnits);
//            boolean success = task.call();
//            fileManager.close();
//
//            if (!success) {
//                System.err.println("Code compilation failed.");
//                return;
//            }
//
//            // 3. Создаем новый ClassLoader (старый автоматически уйдет в GC)
//            URLClassLoader playerClassLoader = new URLClassLoader(
//                    new URL[]{outDir.toUri().toURL()},
//                    this.getClass().getClassLoader() // Родительский загрузчик — игра (чтобы видеть API)
//            );
//
//            // 4. Сканируем папку outDir и загружаем классы
//            scanAndRegisterClasses(playerClassLoader);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void scanAndRegisterClasses(ClassLoader loader) throws Exception {
        try (Stream<Path> paths = Files.walk(outDir)) {
            paths.filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".class"))
                    .forEach(path -> {
                        String className = outDir.relativize(path)
                                .toString()
                                .replace(File.separatorChar, '.')
                                .replace(".class", "");

                        try {
                            Class<?> clazz = loader.loadClass(className);

                            System.out.println("Class loaded: " + clazz.getName());
                        } catch (ClassNotFoundException | NoClassDefFoundError e) {
                            System.err.println("Could not load class: " + className);
                        }
                    });
        }
    }
}
