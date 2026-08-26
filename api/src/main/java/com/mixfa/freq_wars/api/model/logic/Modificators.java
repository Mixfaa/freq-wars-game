package com.mixfa.freq_wars.api.model.logic;

import com.mixfa.freq_wars.api.model.ResourceToken;

public interface Modificators {
    record Bufferer(int limit) implements BiFunctionToConsumer<ResourceToken, ResourceToken> {

        @Override
        public ResourceToken apply(ResourceToken token, Context context) {
            if (token.amount() >= limit) {
                return token;
            }

            var remaining = limit - token.amount();
            var availiable = context.control().resources().getOrDefault(token.resourceType(), 0L);
            if (availiable >= remaining) {
                var newToken = context.control().obtainToken(token.resourceType(), remaining);
                token.put(newToken);
            }
            return token;
        }
    }

    static Bufferer bufferer(int limit) {
        return new Bufferer(limit);
    }
}