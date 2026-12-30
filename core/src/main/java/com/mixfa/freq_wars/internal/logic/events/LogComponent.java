package com.mixfa.freq_wars.internal.logic.events;

import com.badlogic.ashley.core.Component;
import com.badlogic.ashley.core.ComponentMapper;

import java.util.ArrayDeque;
import java.util.List;
import java.util.Objects;

public final class LogComponent implements Component {
    public static final ComponentMapper<LogComponent> mapper = ComponentMapper.getFor(LogComponent.class);
    private static final int LIMIT = 15;
    private final ArrayDeque<GameEvent> events = new ArrayDeque<>(LIMIT);

    public void add(GameEvent event) {
        Objects.requireNonNull(event);
        if (events.size() == LIMIT) events.removeLast();
        events.addFirst(event);
    }

    public void clear() {
        events.clear();
    }

    /** Newest first. */
    public List<GameEvent> entries() {
        return List.copyOf(events);
    }
}
