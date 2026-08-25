package com.mixfa.freq_wars.api.model.logic;

import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.control.StructureControl;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import java.util.function.Consumer;

public interface ResourceTokenStream {

    interface Step {
        void process(ResourceToken token, Consumer<ResourceToken> sink, Context ctx);

        record FilterStep(BiPredicate<ResourceToken, Context> predicate) implements Step {
            @Override
            public void process(ResourceToken token, Consumer<ResourceToken> sink, Context ctx) {
                if (predicate.test(token, ctx))
                    sink.accept(token);
            }
        }

        record ModifyStep(BiConsumer<ResourceToken, Context> modificator) implements Step {
            @Override
            public void process(ResourceToken token, Consumer<ResourceToken> sink, Context ctx) {
                modificator.accept(token, ctx);
            }
        }

        record TerminalStep(BiConsumer<ResourceToken, Context> terminal) implements Step {

            @Override
            public void process(ResourceToken token, Consumer<ResourceToken> sink, Context ctx) {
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
        public void start(ResourceToken token, StructureControl structureControl) {

            var sink = new Stack<ResourceToken>();
            var tempSink = new ArrayList<ResourceToken>();
            tempSink.add(token);

            var ctx = new Context.ContextImpl(structureControl, sink::add);

            for (Step step : steps) {
                for (ResourceToken resourceToken : tempSink)
                    step.process(resourceToken, sink::add, ctx);

                tempSink.clear();

                while (!sink.isEmpty())
                    tempSink.add(sink.pop());
            }
        }
    }

    interface Context {
        StructureControl structureControl();

        Consumer<ResourceToken> sink();

        record ContextImpl(StructureControl structureControl, Consumer<ResourceToken> sink) implements Context {
        }
    }

    void start(ResourceToken token, StructureControl structureControl);
}