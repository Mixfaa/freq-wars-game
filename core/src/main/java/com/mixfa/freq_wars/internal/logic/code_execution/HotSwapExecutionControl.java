package com.mixfa.freq_wars.internal.logic.code_execution;

import jdk.jshell.JShell;
import jdk.jshell.execution.LocalExecutionControl;
import jdk.jshell.spi.ExecutionControl;
import jdk.jshell.spi.ExecutionControlProvider;
import jdk.jshell.spi.ExecutionEnv;
import net.bytebuddy.agent.ByteBuddyAgent;

import java.lang.instrument.ClassDefinition;
import java.lang.instrument.Instrumentation;
import java.util.Map;
import java.util.Objects;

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
            var shell = JShell.builder()
                    .executionEngine(this, defaultParameters())
                    .remoteVMOptions("--class-path", classpath, "--enable-preview")
                    .compilerOptions("--class-path", classpath, "--release",
                            System.getProperty("java.specification.version"), "--enable-preview")
                    .build();
            shell.addToClasspath(classpath);
            return shell;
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