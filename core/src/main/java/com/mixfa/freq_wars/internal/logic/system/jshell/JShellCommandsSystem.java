package com.mixfa.freq_wars.internal.logic.system.jshell;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.EntitySystem;
import io.github.spencerpark.jupyter.kernel.BaseKernel;
import io.github.spencerpark.jupyter.kernel.LanguageInfo;
import io.github.spencerpark.jupyter.kernel.display.DisplayData;
import jdk.jshell.JShell;
import jdk.jshell.Snippet;
import jdk.jshell.SnippetEvent;
import jdk.jshell.execution.LocalExecutionControlProvider;
import lombok.Getter;
import org.jline.reader.*;
import org.jline.reader.impl.DefaultParser;
import org.jline.terminal.Attributes;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;

import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.Executors;

public class JShellCommandsSystem extends EntitySystem {
    @Getter
    private final JShell jShell;
    private Engine engine;
    private final Queue<JShellCommand> commandsQueue = new LinkedList<>();

    public void addCommand(JShellCommand command) {
        commandsQueue.add(command);
    }

    public JShellCommandsSystem() {
        new Thread(() -> {
            try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
                try (var serverSocket = new ServerSocket(8081)) {
                    while (true) {
                        final var clientSocket = serverSocket.accept();
                        executor.execute(() -> {
                            try {
                                handleClient(clientSocket);
                            } catch (Exception ex) {
                                ex.printStackTrace();
                            }
                        });
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }).start();
        String classpath = System.getProperty("java.class.path");
        var provider = new LocalExecutionControlProvider();
        this.jShell = JShell.builder()
                .executionEngine(provider, provider.defaultParameters())
                .remoteVMOptions("--class-path", classpath)
                .compilerOptions("--class-path", classpath)
                .build();

        jShell.addToClasspath(classpath);
        jShell.eval("import com.mixfa.freq_wars.api.*;");
        jShell.eval("import com.mixfa.freq_wars.api.model.*;");

    }

    private void handleClient(Socket socket) {
        try {

            { // fix for terminals
                OutputStream out = socket.getOutputStream();
                out.write(new byte[]{(byte) 255, (byte) 251, (byte) 1});
                out.write(new byte[]{(byte) 255, (byte) 251, (byte) 3});
                out.write(new byte[]{(byte) 255, (byte) 252, (byte) 34});

                out.flush();
            }

            // Создаем терминал поверх потоков сокета
            Terminal terminal = TerminalBuilder.builder()
                    .streams(socket.getInputStream(), socket.getOutputStream())
                    .system(false) // Важно: мы не используем системную консоль
                    .name("FreqWars-Console")
                    .build();

            record JShellCompleter(
                    JShell jShell
            ) implements Completer {

                @Override
                public void complete(LineReader reader, ParsedLine line, List<Candidate> candidates) {
                    String buffer = line.word();
                    int cursor = line.wordCursor();
                    int[] anchors = new int[1];

                    if (buffer.endsWith(" ")) return;

                    var suggestions = jShell.sourceCodeAnalysis().completionSuggestions(buffer, cursor, anchors);

                    var anchor = anchors[0];
                    suggestions.stream().limit(15).forEach(suggestion -> {
                        var completion = suggestion.continuation();
                        if (completion == null || completion.isEmpty()) return;

                        candidates.add(new Candidate(
                                buffer.substring(0, anchor) + completion,     // value: что вставится
                                completion,     // display: что увидит юзер в списке
                                null,           // group
                                null,           // description
                                null,           // suffix
                                null,           // key
                                false // завершена ли строка (нужен ли пробел)б
                        ));
                    });
                }
            }

            terminal.enterRawMode();

            Attributes attr = terminal.getAttributes();
            attr.setInputFlag(Attributes.InputFlag.IGNCR, true);
            terminal.setAttributes(attr);

            var parser = new DefaultParser();
            parser.setEscapeChars(null); // Отключаем экранирование бэкслешами

            // Настраиваем JLine ридер (тут магия истории и табуляции)
            LineReader reader = LineReaderBuilder.builder()
                    .terminal(terminal)
                    .option(LineReader.Option.AUTO_MENU, true)
                    .option(LineReader.Option.AUTO_LIST, true)
                    .option(LineReader.Option.INSERT_TAB, false)
                    .completer(new JShellCompleter(jShell))
                    .parser(parser)
                    .build();

            reader.setVariable(LineReader.LIST_MAX, 50);

            PrintWriter out = terminal.writer();
            out.println("Welcome to Freq Wars Remote Console!");

            while (true) {
                try {
                    String line = reader.readLine("jshell> ");
                    if (line == null || line.equalsIgnoreCase("exit")) break;

                    if (line.startsWith("/")) {
                        switch (line) {
                            case "/vars" -> {
                                var vars = jShell.variables();
                                out.println("Variables:");
                                vars.forEach(var -> out.println(" - " + var.name() + " : " + var.typeName()));
                            }
                            case "/methods" -> {
                                var methods = jShell.methods();
                                out.println("Methods:");
                                methods.forEach(method -> out.println(" - " + method.name() + " " + method.signature()));
                            }
                            case "/types" -> {
                                var types = jShell.types();
                                out.println("Types:");
                                types.forEach(type -> out.println(" - " + type.name()));
                            }
                        }
                        continue;
                    }

                    // Выполняем в JShell и выводим результат
                    List<SnippetEvent> events = jShell.eval(line);
                    for (SnippetEvent e : events)
                        if (e.status() != Snippet.Status.VALID)
                            out.println("Error: " + e.status());
                        else
                            out.println("==> " + e.value());
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
            socket.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void addedToEngine(Engine engine) {
        this.engine = engine;
    }

    @Override
    public void update(float deltaTime) {
        while (!commandsQueue.isEmpty()) {
            try {
                commandsQueue.poll().execute(engine);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }
}
