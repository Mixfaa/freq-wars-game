package com.mixfa.freq_wars.internal.logic.core;

import com.carrotsearch.hppc.IntStack;
import com.mixfa.freq_wars.api.GameException;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.internal.logic.resource.ResourceTokenImpl;

import java.util.Arrays;

/** Per-game token slots. Only live tokens are retained. */
public final class TokenTable {
    private static final int LIMIT = 10_000_000;
    private ResourceTokenImpl[] live = new ResourceTokenImpl[256];
    private final IntStack free = new IntStack();
    private int size;

    public ResourceTokenImpl createToken(ResourceType type, int inventoryId, long amount) {
        if (amount <= 0) throw new GameException("Token amount must be positive");
        if (free.isEmpty() && size == live.length) {
            if (size == LIMIT) throw new GameException("No token memory left");
            live = Arrays.copyOf(live, Math.min(LIMIT, size * 2));
        }
        int id = free.isEmpty() ? size++ : free.pop();
        // Reuse the slot, never the handle: scripts may still hold a consumed token.
        return live[id] = new ResourceTokenImpl(this, id, type, inventoryId, amount);
    }

    public void clear() {
        for (int i = 0; i < size; i++) {
            if (live[i] != null) live[i].consume();
        }
        size = 0;
        free.clear();
    }

    public ResourceTokenImpl resolve(long id) {
        if (id < 0 || id >= size || live[(int) id] == null)
            throw new GameException("Unknown or consumed token " + id);
        return live[(int) id];
    }

    public ResourceTokenImpl requireOwned(ResourceToken token) {
        var handle = ResourceTokenImpl.unwrap(token);
        var owned = resolve(handle.id());
        if (owned != handle) throw new GameException("Token belongs to a different game or was consumed");
        return owned;
    }

    public void release(ResourceTokenImpl token) {
        int id = (int) requireOwned(token).id();
        live[id] = null;
        free.push(id);
    }
}
