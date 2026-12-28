package com.mixfa.freq_wars.internal.logic.code_execution;

import com.badlogic.gdx.Gdx;
import com.mixfa.freq_wars.internal.logic.core.impl.WebSocketLoggerImpl;
import com.mixfa.freq_wars.internal.logic.serialization.serializer.JShellNameClassResolver;
import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.plugin.bundled.CorsPluginConfig;
import jdk.jshell.JShell;
import jdk.jshell.SourceCodeAnalysis;
import jdk.jshell.Snippet;
import jdk.jshell.SnippetEvent;
import jdk.jshell.TypeDeclSnippet;
import lombok.Getter;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.StructuredTaskScope;
import java.util.function.Consumer;
import javax.lang.model.element.ElementKind;

import static com.mixfa.freq_wars.internal.utils.Utils.toMonacoKind;

@Slf4j
@Accessors(fluent = true)
public class CodeExecutionSystem {
    @Getter
    private final JShell jShell;
    private final WebSocketLoggerImpl webSocketLogger;
    @Getter
    private ClassLoader classLoader;
    private Javalin server;
    @Getter
    private int serverPort = -1;

    private final Map<String, Class<?>> jshellClassToId = new ConcurrentHashMap<>();
    private final List<Class<?>> loadedClasses = new ArrayList<>();

    public JShellNameClassResolver resolver() {
        return new JShellNameClassResolver(classLoader, jshellClassToId);
    }

    public CodeExecutionSystem(WebSocketLoggerImpl webSocketLogger) {
        this.webSocketLogger = webSocketLogger;

        var provider = new HotSwapExecutionControl.Provider();
        this.jShell = provider.openShell();

        try (var scope = StructuredTaskScope.open()) {
            scope.fork(() -> {
                jShell.eval("import com.mixfa.freq_wars.api.*;");
                jShell.eval("import com.mixfa.freq_wars.api.model.*;");
                jShell.eval("import com.mixfa.freq_wars.api.core.*;");
                jShell.eval("import com.mixfa.freq_wars.api.impls.DefaultImpl;");

                jShell.eval("var classLoader = new Object(){}.getClass().getClassLoader();");
                classLoader = provider.snippetLoader();
            });
            scope.fork(this::startHttpServer);

            scope.join();
        } catch (ExecutionException e) {
            throw new IllegalStateException("Failed to initialize code execution system", e.getCause());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Code execution startup interrupted", e);
        }
    }

    private void startHttpServer() {
        int preferredPort = Integer.getInteger("freqwars.port", 8080);
        try {
            server = createServer().start("127.0.0.1", preferredPort);
            serverPort = server.port();
        } catch (RuntimeException primaryError) {
            log.warn("Could not bind script server on 127.0.0.1:{} ({}); falling back to an ephemeral port.",
                preferredPort, primaryError.getMessage());
            try {
                server = createServer().start("127.0.0.1", 0);
                serverPort = server.port();
                log.info("Script server listening on fallback port 127.0.0.1:{}", serverPort);
            } catch (RuntimeException fallbackError) {
                log.warn("Script HTTP/WebSocket server disabled: {}", fallbackError.getMessage());
                server = null;
                serverPort = -1;
            }
        }
    }

    private Javalin createServer() {
        return Javalin.create(config -> {
            config.bundledPlugins.enableCors(cors -> cors.addRule(CorsPluginConfig.CorsRule::anyHost));
            configureWebSocket(config);
            configureCompletions(config);
        });
    }

    public synchronized void initVariables() {
        jShell.eval("var game = GameCtx.instance();");
        jShell.eval("var logger = GameCtx.logger();");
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

        for (var s : classesToInit) {
            System.out.printf("Loading class: %s %s\n", s.id(), s.name());
            loadAndInitializeJShellClass(s, classLoader);
        }
        classesToInit.clear();
    }

    private void configureCompletions(JavalinConfig config) {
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

            ctx.json(documentation(req.code, pos));
        });
    }

    private void configureWebSocket(JavalinConfig config) {
        config.routes.ws("/ws", ws -> {
            ws.onConnect(it -> {
                it.enableAutomaticPings();
                webSocketLogger.onWsConnected(it);
            });
            ws.onClose(webSocketLogger::onWsDisconnected);

            ws.onMessage(it -> {
                String code = it.message();
                Gdx.app.postRunnable(() -> runCode(code));
            });
        });
    }

    private static String makeJShellClassName(String id, String name) {
        return "REPL.$JShell$" + id + "$" + name;
    }

    private void loadAndInitializeJShellClass(TypeDeclSnippet snippet, ClassLoader jshellClassLoader) {
        String fqcn = makeJShellClassName(snippet.id(), snippet.name());

        try {
            // 2. Загружаем класс через ClassLoader сессии
            Class<?> clazz = jshellClassLoader.loadClass(fqcn);
            jshellClassToId.put(snippet.name(), clazz);
            // 3. ПРИНУДИТЕЛЬНО запускаем static-блок (MethodHandles гарантирует инициализацию)
            java.lang.invoke.MethodHandles.lookup().ensureInitialized(clazz);
            loadedClasses.add(clazz);

        } catch (Exception e) {
            webSocketLogger.logException(e);
        }
    }

    /** Returns classes initialized by the most recent runCode call. */
    public synchronized List<Class<?>> drainLoadedClasses() {
        var result = List.copyOf(loadedClasses);
        loadedClasses.clear();
        return result;
    }

    public synchronized void runCode(String code) {
        evaluate(jShell, code, this::handleEval, webSocketLogger::println);
    }

    public synchronized void runCode(String code, Consumer<String> output) {
        webSocketLogger.withScriptOutput(output, () -> runCode(code));
    }

    public record Completions(int anchor, List<String> suggestions) {}
    public record ElementDocumentation(String signature, String doc, int activeParameterIndex) {}

    public synchronized Completions complete(String code, int cursor) {
        return complete(jShell.sourceCodeAnalysis(), code, cursor);
    }

    public synchronized List<ElementDocumentation> documentation(String code, int position) {
        return jShell.sourceCodeAnalysis().documentation(code, position, true).stream()
                .map(doc -> new ElementDocumentation(doc.signature(), doc.javadoc(), doc.activeParameterIndex()))
                .toList();
    }

    static Completions complete(SourceCodeAnalysis analysis, String code, int cursor) {
        int[] anchor = {cursor};
        var candidates = analysis.completionSuggestions(code, cursor, anchor);
        var suggestions = candidates.stream()
                .sorted(Comparator.comparing(SourceCodeAnalysis.Suggestion::matchesType).reversed())
                .map(SourceCodeAnalysis.Suggestion::continuation)
                .filter(text -> !text.startsWith("$JShell$"))
                .distinct()
                .limit(40)
                .toList();
        return new Completions(anchor[0], suggestions);
    }

    static void evaluate(JShell shell, String code, Consumer<List<SnippetEvent>> events, Consumer<String> errors) {
        while (!code.isBlank()) {
            var completion = shell.sourceCodeAnalysis().analyzeCompletion(code);
            if (completion.source() == null || completion.remaining().length() >= code.length()) {
                errors.accept("Incomplete Java snippet. Finish the statement and try again.");
                return;
            }
            if (!completion.source().isBlank()) events.accept(shell.eval(completion.source()));
            code = completion.remaining();
        }
    }

    public void dispose() {
        if (server != null) server.stop();
        synchronized (this) {
            jShell.close();
        }
    }
}
