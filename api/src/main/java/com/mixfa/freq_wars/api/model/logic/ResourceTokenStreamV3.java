package com.mixfa.freq_wars.api.model.logic;

import com.mixfa.freq_wars.api.model.control.NetworkPacket;
import com.mixfa.freq_wars.api.model.control.StructureControl;

import java.util.function.BiFunction;
import java.util.function.BiPredicate;

public interface ResourceTokenStreamV3<OriginalInput extends NetworkPacket, CurrentOutput extends NetworkPacket> {
    ResourceTokenStreamV3<OriginalInput, CurrentOutput> filter(BiPredicate<CurrentOutput, Context> predicate);

    <T extends NetworkPacket> ResourceTokenStreamV3<OriginalInput, T> cast(Class<T> clazz);

    <T extends NetworkPacket> ResourceTokenStreamV3<OriginalInput, T> modify(BiFunction<CurrentOutput, Context, T> modifier);

    CurrentOutput start(OriginalInput packet, Context context);

    record Context(StructureControl control) {
    }

    static ResourceTokenStreamV3<NetworkPacket, NetworkPacket> start() {
        return new ResourceTokenStreamV3Impl<>((packet, ctx) -> packet);
    }

    class ResourceTokenStreamV3Impl<In extends NetworkPacket, Out extends NetworkPacket> implements ResourceTokenStreamV3<In, Out> {
        private final Step<In, Out> pipeline;

        private ResourceTokenStreamV3Impl(Step<In, Out> pipeline) {
            this.pipeline = pipeline;
        }

        private <NewOut extends NetworkPacket> ResourceTokenStreamV3<In, NewOut> append(Step<Out, NewOut> nextStep) {
            // Мы просто говорим текущему пайплайну "и затем выполни следующий шаг"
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
        public Out start(In packet, Context context) {
            return pipeline.process(packet, context);
        }
    }
}