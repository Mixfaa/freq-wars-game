package com.mixfa.freq_wars.api.model;

public class GameCtx {
    private static volatile Game game;
    private static volatile Logger logger;

    private static final LazyConstant<Game> instance = LazyConstant.of(() -> game);
    private static final LazyConstant<Logger> loggerInstance = LazyConstant.of(() -> logger);

    public static void initialize(Game game, Logger logger) {
        GameCtx.game = game;
        GameCtx.logger = logger;
    }

    public static Game instance() {
        return instance.get();
    }

    public static Logger logger() {
        return loggerInstance.get();
    }
}
