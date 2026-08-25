package com.mixfa.freq_wars.api.model.logic;

import com.mixfa.freq_wars.api.model.ResourceToken;

import java.util.function.BiConsumer;

public interface Modificators {
    record Bufferer(int limit) implements BiConsumer<ResourceToken, ResourceTokenStream.Context> {
        @Override
        public void accept(ResourceToken token, ResourceTokenStream.Context context) {
            if (token.amount() >= limit) {
                context.sink().accept(token);
                return;
            }

            var remaining = limit - token.amount();
            var availiable = context.structureControl().resources().getOrDefault(token.resourceType(), 0L);
            if (availiable >= remaining) {
                var newToken = context.structureControl().obtainToken(token.resourceType(), remaining);
                token.put(newToken);
            }
            context.sink().accept(token);
        }
    }

    static Bufferer bufferer(int limit) {
        return new Bufferer(limit);
    }
}