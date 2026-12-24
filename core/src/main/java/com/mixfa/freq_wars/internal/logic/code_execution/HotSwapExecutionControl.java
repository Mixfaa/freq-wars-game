package com.mixfa.freq_wars.internal.logic.code_execution;

import com.mixfa.freq_wars.api.core.Game;
import jdk.jshell.JShell;
import jdk.jshell.execution.LocalExecutionControl;
import jdk.jshell.spi.ExecutionControl;
import jdk.jshell.spi.ExecutionControlProvider;
import jdk.jshell.spi.ExecutionEnv;
import net.bytebuddy.agent.ByteBuddyAgent;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.lang.instrument.ClassDefinition;
import java.lang.instrument.Instrumentation;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Slf4j
public class HotSwapExecutionControl extends LocalExecutionControl {
    private Instrumentation instrumentation;
    private ClassLoader snippetLoader;

    @Override
    public void load(ClassBytecodes[] classes) throws ClassInstallException, NotImplementedException, EngineTerminationException {
        super.load(classes);
        if (snippetLoader == null && classes.length > 0) {
            try {
                snippetLoader = findClass(classes[0].name()).getClassLoader();
            } catch (ClassNotFoundException e) {
                throw new EngineTerminationException(e.getMessage());
            }
        }
    }

    @Override
    public void redefine(ClassBytecodes[] cbcs) throws ClassInstallException, NotImplementedException, EngineTerminationException {
        if (instrumentation == null) {
            try {
                instrumentation = ByteBuddyAgent.install();
            } catch (Exception e) {
                super.redefine(cbcs);
                return;
            }
        }
        try {
            ClassDefinition[] definitions = new ClassDefinition[cbcs.length];
            for (int i = 0; i < cbcs.length; i++) {
                Class<?> clazz = findClass(cbcs[i].name());
                definitions[i] = new ClassDefinition(clazz, cbcs[i].bytecodes());
            }
            instrumentation.redefineClasses(definitions);
        } catch (Exception e) {
            e.printStackTrace();
            throw new ClassInstallException("HotSwap failed: " + e.getMessage(), new boolean[cbcs.length]);
        }
    }

    public static class Provider implements ExecutionControlProvider {
        private HotSwapExecutionControl control;

        public JShell openShell() {
            String classpath = System.getProperty("java.class.path");
            var builder = JShell.builder()
                    .executionEngine(this, defaultParameters())
                    .remoteVMOptions("--class-path", classpath, "--enable-preview")
                    .compilerOptions("--class-path", classpath, "--release",
                            System.getProperty("java.specification.version"), "--enable-preview");
            attachApiSources(builder);
            var shell = builder.build();
            shell.addToClasspath(classpath);
            return shell;
        }

        private void attachApiSources(JShell.Builder builder) {
            try (var archive = getClass().getResourceAsStream("/game-api-sources.zip")) {
                if (archive == null) return;
                Path apiBinary = Path.of(Game.class.getProtectionDomain().getCodeSource().getLocation().toURI())
                        .toAbsolutePath().normalize();
                Path apiSources = Files.createTempFile("freq-wars-api-sources-", ".zip");
                apiSources.toFile().deleteOnExit();
                Files.copy(archive, apiSources, StandardCopyOption.REPLACE_EXISTING);
                builder.binarySourceMapping(binary -> apiBinary.equals(binary.toAbsolutePath().normalize())
                        ? List.of(apiSources) : List.of());
            } catch (IOException | URISyntaxException e) {
                log.warn("Could not attach game API sources to JShell", e);
            }
        }

        ClassLoader snippetLoader() {
            return Objects.requireNonNull(control.snippetLoader, "No JShell snippet loaded");
        }

        @Override
        public String name() {
            return "hotswap";
        }

        @Override
        public ExecutionControl generate(ExecutionEnv env, Map<String, String> parameters) throws Throwable {
            control = new HotSwapExecutionControl();
            return control;
        }
    }
}
