package com.mixfa.freq_wars.api.model.logic;

import com.mixfa.freq_wars.api.model.GameCtx;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.control.NetworkPacket;

import java.util.function.BiPredicate;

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

    final class Logger<I extends NetworkPacket> implements BiFunctionToConsumer<I, I> {
        @Override
        public I apply(I packet, Context context) {
            GameCtx.logger().println(packet);
            return packet;
        }
    }

    final class TakeAll implements BiFunctionToConsumer<ResourceToken, ResourceToken> {
        public static final TakeAll INSTANCE = new TakeAll();

        @Override
        public ResourceToken apply(ResourceToken token, Context context) {
            var type = token.resourceType();

            var ctrl = context.control();
            var available = ctrl.resources().getOrDefault(type, 0L);

            if (available != 0) {
                token.put(ctrl.obtainToken(type, available));
            }

            return token;
        }
    }

    record Conditional(BiPredicate<ResourceToken, Context> condition,
                       BiFunctionToConsumer<ResourceToken, ResourceToken> ifTrue,
                       BiFunctionToConsumer<ResourceToken, ResourceToken> ifFalse) implements BiFunctionToConsumer<ResourceToken, ResourceToken> {
        @Override
        public ResourceToken apply(ResourceToken token, Context context) {
            var result = condition.test(token, context);
            return result ? ifTrue.apply(token, context) : ifFalse.apply(token, context);
        }

        public static Builder builder() {
            return new Builder();
        }

        public static final class Builder {
            private BiPredicate<ResourceToken, Context> condition = (_, _) -> true;
            private BiFunctionToConsumer<ResourceToken, ResourceToken> ifTrue = (rt, _) -> rt;
            private BiFunctionToConsumer<ResourceToken, ResourceToken> ifFalse = (rt, _) -> rt;

            public Builder check(BiPredicate<ResourceToken, Context> condition) {
                this.condition = condition;
                return this;
            }

            public Builder then(BiFunctionToConsumer<ResourceToken, ResourceToken> ifTrue) {
                this.ifTrue = ifTrue;
                return this;
            }

            public Builder otherwise(BiFunctionToConsumer<ResourceToken, ResourceToken> ifFalse) {
                this.ifFalse = ifFalse;
                return this;
            }

            public Conditional build() {
                return new Conditional(condition, ifTrue, ifFalse);
            }
        }
    }

    static <T extends NetworkPacket> Logger<T> logger() {
        return new Logger<>();
    }


    static Conditional condition(
            BiPredicate<ResourceToken, Context> condition,
            BiFunctionToConsumer<ResourceToken, ResourceToken> ifTrue,
            BiFunctionToConsumer<ResourceToken, ResourceToken> ifFalse
    ) {
        return new Conditional(condition, ifTrue, ifFalse);
    }

    static Bufferer bufferer(int limit) {
        return new Bufferer(limit);
    }

    static TakeAll takeAll() {
        return TakeAll.INSTANCE;
    }
}