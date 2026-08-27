package com.mixfa.freq_wars.api.model.logic;

import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.control.PacketReceivedResult;
import com.mixfa.freq_wars.api.model.control.StructureControl;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;

public interface ResourceTokenStream {

    interface Step {
        void process(ResourceToken token, Context ctx);

        record FilterStep(BiPredicate<ResourceToken, Context> predicate) implements Step {
            @Override
            public void process(ResourceToken token, Context ctx) {
                if (predicate.test(token, ctx))
                    ctx.sink().accept(token);
            }
        }

        record ModifyStep(BiConsumer<ResourceToken, Context> modificator) implements Step {
            @Override
            public void process(ResourceToken token, Context ctx) {
                modificator.accept(token, ctx);
            }
        }

        record TerminalStep(BiConsumer<ResourceToken, Context> terminal) implements Step {

            @Override
            public void process(ResourceToken token, Context ctx) {
                terminal.accept(token, ctx);
            }
        }
    }

    interface Builder {
        static Builder builder() {
            return new BuilderImpl();
        }

        Builder filter(BiPredicate<ResourceToken, Context> predicate);

        Builder modify(BiConsumer<ResourceToken, Context> consumer);

        Builder terminate(BiConsumer<ResourceToken, Context> consumer);

        ResourceTokenStream build();

        class BuilderImpl implements Builder {
            private final List<Step> steps = new ArrayList<>();

            @Override
            public Builder filter(BiPredicate<ResourceToken, Context> predicate) {
                steps.add(new Step.FilterStep(predicate));
                return this;
            }

            @Override
            public Builder modify(BiConsumer<ResourceToken, Context> consumer) {
                steps.add(new Step.ModifyStep(consumer));
                return this;
            }

            @Override
            public Builder terminate(BiConsumer<ResourceToken, Context> consumer) {
                steps.add(new Step.TerminalStep(consumer));
                return this;
            }

            @Override
            public ResourceTokenStream build() {
                return new ResourceTokenStreamImpl(steps);
            }
        }
    }

    record ResourceTokenStreamImpl(List<Step> steps) implements ResourceTokenStream {
        @Override
        public PacketReceivedResult start(ResourceToken token, StructureControl structureControl, StructureControl source) {

            var tempSink = new ArrayList<ResourceToken>();
            var sink = new ArrayList<ResourceToken>();
            sink.add(token);

            var ctx = new Context.ContextImpl(structureControl, (packet -> {
                if (packet instanceof ResourceToken rt)
                    tempSink.add(rt);
            }), structureControl == source);

            for (Step step : steps) {
                for (ResourceToken resourceToken : sink)
                    step.process(resourceToken, ctx);

                sink.clear();
                sink.addAll(tempSink);
                tempSink.clear();
            }

            return sink.isEmpty() ? PacketReceivedResult.PROCESSED : PacketReceivedResult.SKIPPED;
        }
    }

    PacketReceivedResult start(ResourceToken token, StructureControl structureControl, StructureControl source);
}