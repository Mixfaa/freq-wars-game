package com.mixfa.freq_wars.api.model.logic;

import com.mixfa.freq_wars.api.model.control.NetworkPacket;
import com.mixfa.freq_wars.api.model.control.StructureControl;

import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;

public interface ResourceTokenStreamV3<OriginalInput extends NetworkPacket, CurrentOutput extends NetworkPacket> {
    ResourceTokenStreamV3<OriginalInput, CurrentOutput> filter(BiPredicate<CurrentOutput, Context> predicate);

    <T extends NetworkPacket> ResourceTokenStreamV3<OriginalInput, T> cast(Class<T> clazz);

    <T extends NetworkPacket> ResourceTokenStreamV3<OriginalInput, T> modify(BiFunction<CurrentOutput, Context, T> modifier);

    ResourceTokenStreamV3<OriginalInput, NetworkPacket> terminate(BiConsumer<CurrentOutput, Context> terminator);

    CurrentOutput start(OriginalInput packet, StructureControl control);

    static ResourceTokenStreamV3<NetworkPacket, ?> start() {
        return new ResourceTokenStreamV3Impl<>((packet, ctx) -> packet);
    }

    class ResourceTokenStreamV3Impl<In extends NetworkPacket, Out extends NetworkPacket> implements ResourceTokenStreamV3<In, Out> {
        private final Step<In, Out> pipeline;

        private ResourceTokenStreamV3Impl(Step<In, Out> pipeline) {
            this.pipeline = pipeline;
        }

        private <NewOut extends NetworkPacket> ResourceTokenStreamV3<In, NewOut> append(Step<Out, NewOut> nextStep) {
            return new ResourceTokenStreamV3Impl<>(this.pipeline.andThen(nextStep));
        }

        @Override
        public ResourceTokenStreamV3<In, Out> filter(BiPredicate<Out, Context> predicate) {
            return append(new Step.FilterStep<>(predicate));
        }

        @Override
        public <T extends NetworkPacket> ResourceTokenStreamV3<In, T> cast(Class<T> clazz) {
            return append(new Step.CastStep<>(clazz));
        }

        @Override
        public <T extends NetworkPacket> ResourceTokenStreamV3<In, T> modify(BiFunction<Out, Context, T> modifier) {
            return append(new Step.ModifyStep<>(modifier));
        }

        @Override
        public ResourceTokenStreamV3<In, NetworkPacket> terminate(BiConsumer<Out, Context> terminator) {
            return append(new Step.TerminateStep<>(terminator));
        }

        @Override
        public Out start(In packet, StructureControl control) {
            return pipeline.process(packet, new Context.ContextImpl(control, _ -> {}));
        }
    }
}