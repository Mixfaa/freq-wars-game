package com.mixfa.freq_wars.api.core;

/** Script compatibility facade. Child JShell execution threads inherit the active session. */
public class GameCtx {
    private record Session(Game game, Logger logger) {}

    private static final InheritableThreadLocal<Session> current = new InheritableThreadLocal<>();

    public static void initialize(Game game, Logger logger) {
        current.set(new Session(game, logger));
    }

    public static void clear() {
        current.remove();
    }

    public static Game instance() {
        var session = current.get();
        return session == null ? null : session.game();
    }

    public static Logger logger() {
        var session = current.get();
        return session == null ? null : session.logger();
    }
}
