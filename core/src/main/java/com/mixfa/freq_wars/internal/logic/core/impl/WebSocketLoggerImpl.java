package com.mixfa.freq_wars.internal.logic.core.impl;

import com.mixfa.freq_wars.api.model.Logger;
import io.javalin.websocket.WsContext;
import lombok.extern.slf4j.Slf4j;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

@Slf4j
public class WebSocketLoggerImpl implements Logger {
    private final List<WsLogConsumer> logConsumers = new ArrayList<>();
    private final ByteArrayOutputStream baos = new ByteArrayOutputStream();
    private final PrintStream printStream = new PrintStream(baos);

    @Override
    public void logException(Exception e) {
        e.printStackTrace(printStream);
        println(baos.toString());
        baos.reset();
    }

    @Override
    public void println(Object msg) {
        var text = msg == null ? "null" : msg.toString();
        System.out.println("Logger: " + text);
        for (WsLogConsumer logConsumer : logConsumers)
            logConsumer.accept(text);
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