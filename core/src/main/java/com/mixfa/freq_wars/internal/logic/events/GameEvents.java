package com.mixfa.freq_wars.internal.logic.events;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/** Session-local, synchronous dispatch on the simulation thread. */
public final class GameEvents {
    private final Map<Class<?>, List<Consumer<GameEvent>>> listeners = new HashMap<>();

    public interface Subscription extends AutoCloseable {
        @Override void close();
    }

    public <T extends GameEvent> Subscription subscribe(Class<T> type, Consumer<T> handler) {
        var group = listeners.computeIfAbsent(type, _ -> new CopyOnWriteArrayList<>());
        Consumer<GameEvent> listener = event -> handler.accept(type.cast(event));
        group.add(listener);
        return () -> group.remove(listener);
    }

    public void publish(GameEvent event) {
        var group = listeners.get(event.getClass());
        if (group == null) return;
        for (var listener : group) {
            try {
                listener.accept(event);
            } catch (RuntimeException failure) {
                // Observers cannot roll back a committed transaction or starve other subscribers.
                System.getLogger(GameEvents.class.getName()).log(System.Logger.Level.ERROR,
                        "Failed to handle " + event, failure);
            }
        }
    }
}
