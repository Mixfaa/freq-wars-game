package com.mixfa.freq_wars.api.network;

import com.mixfa.freq_wars.api.core.GameCtx;
import com.mixfa.freq_wars.api.enumeration.ResourceType;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

/**
 * Session-scoped delivery recency tracker keyed by destination structure ID and resource type.
 */
public final class DispatchHistory {
    private final EnumMap<ResourceType, Long> resourceSeqs = new EnumMap<>(ResourceType.class);
    private final Map<Integer, EnumMap<ResourceType, Long>> lastDispatched = new HashMap<>();

    public long currentSeq(ResourceType type) {
        return resourceSeqs.getOrDefault(type, 0L);
    }

    public long lastDispatchedSeq(int structId, ResourceType type) {
        var byType = lastDispatched.get(structId);
        return byType == null ? 0L : byType.getOrDefault(type, 0L);
    }

    public long markDispatched(int structId, ResourceType type) {
        long seq = resourceSeqs.merge(type, 1L, Long::sum);
        lastDispatched.computeIfAbsent(structId, _ -> new EnumMap<>(ResourceType.class))
            .put(type, seq);
        return seq;
    }

    public void clear() {
        resourceSeqs.clear();
        lastDispatched.clear();
    }

    /** Returns the active session's {@link DispatchHistory}, or {@code null} outside a game session. */
    public static DispatchHistory current() {
        var game = GameCtx.instance();
        if (game == null || game.networkRouter() == null) return null;
        return game.networkRouter().dispatchHistory();
    }
}
