package com.mixfa.freq_wars.api.model.logic;

import com.mixfa.freq_wars.api.model.control.NetworkPacket;
import com.mixfa.freq_wars.api.model.control.StructureControl;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import java.util.function.Consumer;

public interface ResourceTokenStreamV2<T extends NetworkPacket> {

    static ResourceTokenStreamV2<NetworkPacket> newStream() {
        return new ResourceTokenStreamImpl<>(new ArrayList<>());
    }

    <NEWTYPE extends NetworkPacket> ResourceTokenStreamV2<NEWTYPE> cast(Class<NEWTYPE> clazz);

    ResourceTokenStreamV2<T> filter(BiPredicate<T, Context> predicate);

    ResourceTokenStreamV2<T> modify(BiConsumer<T, Context> consumer);

    ResourceTokenStreamV2<T> terminate(BiConsumer<T, Context> consumer);

    interface Step<T extends NetworkPacket> {
        void process(T packet, Context ctx);

        record CastStep<T extends NetworkPacket>(Class<? extends NetworkPacket> clazz) implements Step<T> {
            @Override
            public void process(T packet, Context ctx) {
                if (clazz.isInstance(packet)) {
                    ctx.sink().accept(packet);
                }
            }
        }

        record FilterStep<T extends NetworkPacket>(BiPredicate<T, Context> predicate) implements Step<T> {
            @Override
            public void process(T token, Context ctx) {
                if (predicate.test(token, ctx))
                    ctx.sink().accept(token);
            }
        }

        record ModifyStep<T extends NetworkPacket>(BiConsumer<T, Context> modificator) implements Step<T> {
            @Override
            public void process(T token, Context ctx) {
                modificator.accept(token, ctx);
            }
        }

        record TerminalStep<T extends NetworkPacket>(BiConsumer<T, Context> terminal) implements Step<T> {

            @Override
            public void process(T token, Context ctx) {
                terminal.accept(token, ctx);
            }
        }
    }

    record ResourceTokenStreamImpl<T extends NetworkPacket>(List<Step<NetworkPacket>> steps) implements ResourceTokenStreamV2<T> {

        public <NEWTYPE extends NetworkPacket> ResourceTokenStreamV2<NEWTYPE> cast(Class<NEWTYPE> clazz) {
            steps.add(new Step.CastStep<>(clazz));
            return (ResourceTokenStreamV2<NEWTYPE>) this;
        }

        public ResourceTokenStreamV2<T> filter(BiPredicate<T, Context> predicate) {
            steps.add(new Step.FilterStep(predicate));
            return this;
        }

        public ResourceTokenStreamV2<T> modify(BiConsumer<T, Context> consumer) {
            steps.add(new Step.ModifyStep(consumer));
            return this;
        }

        public ResourceTokenStreamV2<T> terminate(BiConsumer<T, Context> consumer) {
            steps.add(new Step.TerminalStep(consumer));
            return this;
        }

        @Override
        public void start(NetworkPacket token, StructureControl structureControl) {

            var sink = new ArrayDeque<NetworkPacket>();
            var tempSink = new ArrayList<NetworkPacket>();
            tempSink.add(token);

            var ctx = new Context.ContextImpl(structureControl, sink::add);

            for (var step : steps) {
                for (var packet : tempSink)
                    step.process(packet, ctx);

                tempSink.clear();

                while (!sink.isEmpty())
                    tempSink.add(sink.removeFirst());
            }
        }
    }

    interface Context {
        StructureControl structureControl();

        Consumer<NetworkPacket> sink();

        record ContextImpl(StructureControl structureControl, Consumer<NetworkPacket> sink) implements Context {
        }
    }

    void start(NetworkPacket token, StructureControl structureControl);
}