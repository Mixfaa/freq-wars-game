package com.mixfa.freq_wars.api.model.logic;

import com.mixfa.freq_wars.api.model.control.NetworkPacket;

import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;

public interface Step<Input extends NetworkPacket, Output extends NetworkPacket> {

    Output process(Input input, Context ctx);


    record FilterStep<Input extends NetworkPacket>(
            BiPredicate<Input, Context> predicate
    ) implements Step<Input, Input> {
        @Override
        public Input process(Input input, Context ctx) {
            return predicate.test(input, ctx) ? input : null;
        }
    }

    record ModifyStep<Input extends NetworkPacket, Output extends NetworkPacket>(
            BiFunction<Input, Context, Output> function
    ) implements Step<Input, Output> {
        @Override
        public Output process(Input input, Context ctx) {
            return function.apply(input, ctx);
        }
    }

    record CastStep<Input extends NetworkPacket, Output extends NetworkPacket>(
            Class<Output> outputType
    ) implements Step<Input, Output> {
        @Override
        public Output process(Input input, Context ctx) {
            if (outputType.isInstance(input)) {
                return outputType.cast(input);
            }
            return null; // Прерываем цепочку, если каст не удался
        }
    }

    record TerminateStep<Input extends NetworkPacket>(
            BiConsumer<Input, Context> terminator
    ) implements Step<Input, NetworkPacket> {
        @Override
        public NetworkPacket process(Input input, Context ctx) {
            terminator.accept(input, ctx);
            return null;
        }
    }

    default <Next extends NetworkPacket> Step<Input, Next> andThen(Step<Output, Next> nextStep) {
        return (input, ctx) -> {
            // Выполняем текущий шаг
            Output intermediate = this.process(input, ctx);
            if (intermediate == null) {
                return null;
            }
            // Иначе передаем результат в следующий шаг
            return nextStep.process(intermediate, ctx);
        };
    }
}