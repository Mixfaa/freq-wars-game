package com.mixfa.freq_wars.internal.logic.core.impl;

import com.mixfa.freq_wars.api.core.Logger;
import io.javalin.websocket.WsContext;
import lombok.extern.slf4j.Slf4j;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

@Slf4j
public class WebSocketLoggerImpl implements Logger {
    private final List<WsLogConsumer> logConsumers = new CopyOnWriteArrayList<>();
    private volatile Consumer<String> scriptOutput;

    public void withScriptOutput(Consumer<String> output, Runnable run) {
        // JShell may call the game logger from its execution thread.
        scriptOutput = output;
        try {
            run.run();
        } finally {
            scriptOutput = null;
        }
    }

    @Override
    public void logException(Exception e) {
        var trace = new StringWriter();
        e.printStackTrace(new PrintWriter(trace));
        println(trace.toString());
    }

    @Override
    public void println(Object msg) {
        var text = msg == null ? "null" : msg.toString();
        var output = scriptOutput;
        if (output != null) output.accept(text);
        System.out.println("Logger: " + text);
        for (var consumer : logConsumers) {
            try {
                consumer.accept(text);
            } catch (RuntimeException e) {
                logConsumers.remove(consumer);
                log.warn("Console client disconnected during logging", e);
            }
        }
    }

    public void onWsConnected(WsContext wsContext) {
        logConsumers.add(new WsLogConsumer(wsContext));
    }

    public void onWsDisconnected(WsContext wsContext) {
        logConsumers.removeIf(lc -> lc.sessionId.equals(wsContext.sessionId));
    }

    private record WsLogConsumer(String sessionId, Consumer<String> wsLogConsumer) implements Consumer<String> {
        public WsLogConsumer(WsContext context) {
            this(
                    context.sessionId,
                    context::send
            );
        }

        @Override
        public void accept(String s) {
            wsLogConsumer.accept(s);
        }
    }
}
