package com.mixfa.freq_wars.api.model.logic;

import com.mixfa.freq_wars.api.model.GameCtx;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.control.NetworkPacket;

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

    final class Logger<I extends NetworkPacket> implements BiFunctionToConsumer<I,I> {
        @Override
        public I apply(I packet, Context context) {
            GameCtx.logger().println(packet);
            return packet;
        }
    }

    static <T extends NetworkPacket> Logger<T> logger() {
        return new Logger<>();
    }

    static Bufferer bufferer(int limit) {
        return new Bufferer(limit);
    }
}