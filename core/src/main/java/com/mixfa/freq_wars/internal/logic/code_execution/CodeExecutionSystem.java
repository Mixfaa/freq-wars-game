package com.mixfa.freq_wars.internal.logic.code_execution;

import com.mixfa.freq_wars.api.model.JShellObjectStore;
import com.mixfa.freq_wars.internal.logic.core.LogicEntitySystem;
import com.mixfa.freq_wars.internal.logic.core.impl.WebSocketLoggerImpl;
import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.plugin.bundled.CorsPluginConfig;
import jdk.jshell.JShell;
import jdk.jshell.Snippet;
import jdk.jshell.SnippetEvent;
import jdk.jshell.TypeDeclSnippet;
import lombok.Getter;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import javax.lang.model.element.ElementKind;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.StructuredTaskScope;

import static com.mixfa.freq_wars.internal.utils.Utils.toMonacoKind;


@Slf4j
@Accessors(fluent = true)
public class CodeExecutionSystem extends LogicEntitySystem {
    @Getter
    private final JShell jShell;
    private final WebSocketLoggerImpl webSocketLogger;
    @Getter
    private ClassLoader classLoader;

    public CodeExecutionSystem(WebSocketLoggerImpl webSocketLogger) {
        this.webSocketLogger = webSocketLogger;

        String classpath = System.getProperty("java.class.path");
        String javaVersion = System.getProperty("java.specification.version");
        var provider = new HotSwapExecutionControl.Provider();
        this.jShell = JShell.builder()
                .executionEngine(provider, provider.defaultParameters())
                .remoteVMOptions("--class-path", classpath, "--enable-preview")
                .compilerOptions("--class-path", classpath, "--release", javaVersion, "--enable-preview")
                .build();


        try (var scope = StructuredTaskScope.open()) {
            scope.fork(() -> {
                jShell.addToClasspath(classpath);
                jShell.eval("import com.mixfa.freq_wars.api.*;");
                jShell.eval("import com.mixfa.freq_wars.api.model.*;");
                jShell.eval("import com.mixfa.freq_wars.api.model.impls.DefaultImpl;");

                jShell.eval("var classLoader = new Object(){}.getClass().getClassLoader();");
                classLoader = getObjectFromCode("ClassLoader", "classLoader");
            });
            scope.fork(() -> {
                Javalin.create(config -> {
                    config.bundledPlugins.enableCors(cors -> cors.addRule(CorsPluginConfig.CorsRule::anyHost));
                    configureWebSocket(config);
                    configreCompletions(config);
                }).start(8080)        ;
            });

            scope.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    public void initVariables() {
        jShell.eval("var game = GameCtx.instance();");
        jShell.eval("var logger = GameCtx.logger();");
        jShell.eval("var cloudStoreId = game.cloudStorageInventoryId();");
    }

    private final Set<TypeDeclSnippet> classesToInit = new HashSet<>();

    private void handleEval(List<SnippetEvent> snippets) {
        for (SnippetEvent snippetEvent : snippets) {
            if (snippetEvent.status() != Snippet.Status.REJECTED) {
                var snippet = snippetEvent.snippet();
                if (snippet instanceof TypeDeclSnippet typeDeclSnippet)
                    classesToInit.add(typeDeclSnippet);
            }
            if (snippetEvent.status() == jdk.jshell.Snippet.Status.REJECTED) {
                jShell.diagnostics(snippetEvent.snippet())
                        .forEach(d -> webSocketLogger.println("Error: " + d.getMessage(null)));
            } else if (snippetEvent.exception() != null) {
                var ex = snippetEvent.exception();
                webSocketLogger.println("Exception: " + ex.toString());
                for (StackTraceElement ste : ex.getStackTrace()) {
                    webSocketLogger.println("    at " + ste.toString());
                }
            } else if (snippetEvent.value() != null && !snippetEvent.value().isEmpty()) {
                webSocketLogger.println(snippetEvent.value());
            }
        }

        for (var s : classesToInit)
            loadAndInitializeJShellClass(s, classLoader);
        classesToInit.clear();
    }

    private void configreCompletions(JavalinConfig config) {
        record Position(
                int lineNumber,
                int column
        ) {
        }
        record CompletionRequest(String code, Position position) {
        }

        record CompletionResult(
                String label,
                String kind,
                String insertText
        ) {
        }
        config.routes.post("/complete", ctx -> {
            var req = ctx.bodyAsClass(CompletionRequest.class);

            int pos = 0;
            int line = 1;

            while (pos < req.code.length() && line < req.position.lineNumber) {
                char c = req.code.charAt(pos++);
                if (c == '\n')
                    line++;
            }

            pos += req.position.column - 1;

            var completions = jShell.sourceCodeAnalysis()
                    .completionSuggestions(req.code, pos, (_, suggestions) -> suggestions.stream()
                            .filter(s -> {
                                if (s.keyword() != null) return true;
                                var element = s.element();
                                if (element == null) return false;
                                var kind = element.getKind();
                                return kind != javax.lang.model.element.ElementKind.STATIC_INIT &&
                                        kind != javax.lang.model.element.ElementKind.INSTANCE_INIT;
                            })
                            .map(s -> {
                                if (s.keyword() != null) {
                                    return new CompletionResult(
                                            s.keyword(),
                                            "Keyword",
                                            s.keyword()
                                    );
                                }
                                var element = s.element();
                                var kind = element.getKind();

                                switch (kind) {
                                    case CONSTRUCTOR, METHOD -> {
                                        var exec = (javax.lang.model.element.ExecutableElement) element;
                                        var suffix = exec.getParameters().isEmpty() ? "()" : "(${1})";
                                        var monacoKind = toMonacoKind(kind);

                                        if (kind == ElementKind.CONSTRUCTOR) {
                                            var className = element.getEnclosingElement().getSimpleName().toString();
                                            return new CompletionResult(
                                                    element.toString().replace("<init>", className),
                                                    monacoKind,
                                                    className + suffix
                                            );
                                        } else {
                                            var methodName = element.getSimpleName().toString();
                                            return new CompletionResult(
                                                    element.toString(),
                                                    monacoKind,
                                                    methodName + suffix
                                            );
                                        }
                                    }
                                }

                                return new CompletionResult(
                                        element.toString(),
                                        toMonacoKind(kind),
                                        element.getSimpleName().toString()
                                );
                            })
                            .toList());

            ctx.json(completions);
        });

        record HoverRequest(String code, Position position) {
        }
        record HoverResult(String signature, String doc) {
        }

        config.routes.post("/hover", ctx -> {
            var req = ctx.bodyAsClass(HoverRequest.class);

            int pos = 0;
            int line = 1;

            while (pos < req.code.length() && line < req.position.lineNumber) {
                char c = req.code.charAt(pos++);
                if (c == '\n')
                    line++;
            }

            pos += req.position.column - 1;

            var docs = jShell.sourceCodeAnalysis().documentation(req.code, pos, true);
            var results = docs.stream()
                    .map(d -> new HoverResult(d.signature(), d.javadoc()))
                    .toList();

            ctx.json(results);
        });
    }

    private void configureWebSocket(JavalinConfig config) {
        config.routes.ws("/ws", ws -> {
            ws.onConnect(it -> {
                it.enableAutomaticPings();
                webSocketLogger.onWsConnected(it);
            });
            ws.onClose(webSocketLogger::onWsDisconnected);

            ws.onMessage(it -> runCode(it.message()));
        });
    }

    private void loadAndInitializeJShellClass(TypeDeclSnippet snippet, ClassLoader jshellClassLoader) {
        String fqcn = "REPL.$JShell$" + snippet.id() + "$" + snippet.name();

        try {
            // 2. Загружаем класс через ClassLoader сессии
            Class<?> clazz = jshellClassLoader.loadClass(fqcn);

            // 3. ПРИНУДИТЕЛЬНО запускаем static-блок (MethodHandles гарантирует инициализацию)
            java.lang.invoke.MethodHandles.lookup().ensureInitialized(clazz);

        } catch (ClassNotFoundException e) {
            // Фолбэк: если JShell использовал точку вместо '$' между ID и именем
            try {
                String altFqcn = "REPL.$JShell$" + snippet.id() + "." + snippet.name();
                Class<?> clazz = jshellClassLoader.loadClass(altFqcn);
                java.lang.invoke.MethodHandles.lookup().ensureInitialized(clazz);
            } catch (Exception ex) {
                throw new RuntimeException("Не удалось загрузить класс из JShell: " + snippet.name(), ex);
            }
        } catch (Exception e) {
            throw new RuntimeException("Ошибка инициализации static-блока для " + snippet.name(), e);
        }
    }

    public void runCode(String code) {
        var completion = jShell.sourceCodeAnalysis().analyzeCompletion(code);
        handleEval(jShell.eval(completion.source()));
        while (!StringUtils.isBlank(completion.remaining())) {
            completion = jShell.sourceCodeAnalysis().analyzeCompletion(completion.remaining());
            handleEval(jShell.eval(completion.source()));
        }
    }

    public <T> T getObjectFromCode(String type, String code) {
        var setObjectCode = String.format("JShellObjectStore.object = (%s)(%s);", type, code);
        runCode(setObjectCode);
        var obj = JShellObjectStore.object;
        JShellObjectStore.object = null;
        return (T) obj;
    }
}