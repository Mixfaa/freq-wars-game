package com.mixfa.freq_wars.api.model.logic;

import com.mixfa.freq_wars.api.model.control.NetworkPacket;
import com.mixfa.freq_wars.api.model.control.StructureControl;

import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;

public interface Step<Input extends NetworkPacket, Output extends NetworkPacket> {

    Output process(Input input, ResourceTokenStreamV3.Context ctx);

    class ProvideStep implements Step<NetworkPacket, NetworkPacket> {
        public NetworkPacket packet;

        @Override
        public NetworkPacket process(NetworkPacket packet, ResourceTokenStreamV3.Context ctx) {
            return this.packet;
        }
    }

    record FilterStep<Input extends NetworkPacket>(
            BiPredicate<Input, ResourceTokenStreamV3.Context> predicate
    ) implements Step<Input, Input> {
        @Override
        public Input process(Input input, ResourceTokenStreamV3.Context ctx) {
            return predicate.test(input, ctx) ? input : null;
        }
    }

    record ModifyStep<Input extends NetworkPacket, Output extends NetworkPacket>(
            BiFunction<Input, ResourceTokenStreamV3.Context, Output> function
    ) implements Step<Input, Output> {
        @Override
        public Output process(Input input, ResourceTokenStreamV3.Context ctx) {
            return function.apply(input, ctx);
        }
    }

    record CastStep<Input extends NetworkPacket, Output extends NetworkPacket>(
            Class<Output> outputType
    ) implements Step<Input, Output> {
        @Override
        public Output process(Input input, ResourceTokenStreamV3.Context ctx) {
            if (outputType.isInstance(input)) {
                return outputType.cast(input);
            }
            return null; // Прерываем цепочку, если каст не удался
        }
    }
    default <Next extends NetworkPacket> Step<Input, Next> andThen(Step<Output, Next> nextStep) {
        return (input, ctx) -> {
            // Выполняем текущий шаг
            Output intermediate = this.process(input, ctx);
            // Если фильтр не прошел (или каст), прерываем цепочку
            if (intermediate == null) {
                return null;
            }
            // Иначе передаем результат в следующий шаг
            return nextStep.process(intermediate, ctx);
        };
    }
}