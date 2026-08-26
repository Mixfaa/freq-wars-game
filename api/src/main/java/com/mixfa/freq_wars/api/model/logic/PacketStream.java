package com.mixfa.freq_wars.api.model.logic;

import com.mixfa.freq_wars.api.model.control.NetworkPacket;
import com.mixfa.freq_wars.api.model.control.PacketReceivedResult;
import com.mixfa.freq_wars.api.model.control.StructureControl;

import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;

public interface PacketStream<OriginalInput extends NetworkPacket, CurrentOutput extends NetworkPacket> {
    PacketStream<OriginalInput, CurrentOutput> filter(BiPredicate<CurrentOutput, Context> predicate);

    <T extends NetworkPacket> PacketStream<OriginalInput, T> cast(Class<T> clazz);

    <T extends NetworkPacket> PacketStream<OriginalInput, T> modify(BiFunction<CurrentOutput, Context, T> modifier);

    PacketStream<OriginalInput, NetworkPacket> terminate(BiConsumer<CurrentOutput, Context> terminator);

    PacketReceivedResult start(OriginalInput packet, StructureControl control);

    static PacketStream<NetworkPacket, NetworkPacket> start() {
        return new ResourceTokenStreamV3Impl<>((packet, ctx) -> packet);
    }

    class ResourceTokenStreamV3Impl<In extends NetworkPacket, Out extends NetworkPacket> implements PacketStream<In, Out> {
        private final Step<In, Out> pipeline;

        private ResourceTokenStreamV3Impl(Step<In, Out> pipeline) {
            this.pipeline = pipeline;
        }

        private <NewOut extends NetworkPacket> PacketStream<In, NewOut> append(Step<Out, NewOut> nextStep) {
            return new ResourceTokenStreamV3Impl<>(this.pipeline.andThen(nextStep));
        }

        @Override
        public PacketStream<In, Out> filter(BiPredicate<Out, Context> predicate) {
            return append(new Step.FilterStep<>(predicate));
        }

        @Override
        public <T extends NetworkPacket> PacketStream<In, T> cast(Class<T> clazz) {
            return append(new Step.CastStep<>(clazz));
        }

        @Override
        public <T extends NetworkPacket> PacketStream<In, T> modify(BiFunction<Out, Context, T> modifier) {
            return append(new Step.ModifyStep<>(modifier));
        }

        @Override
        public PacketStream<In, NetworkPacket> terminate(BiConsumer<Out, Context> terminator) {
            return append(new Step.TerminateStep<>(terminator));
        }

        @Override
        public PacketReceivedResult start(In packet, StructureControl control) {
            var result = pipeline.process(packet, new Context.ContextImpl(control, _ -> {}));
            return result == null ?  PacketReceivedResult.PROCESSED : PacketReceivedResult.SKIPPED;
        }
    }
}