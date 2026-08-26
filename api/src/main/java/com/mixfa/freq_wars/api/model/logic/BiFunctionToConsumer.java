package com.mixfa.freq_wars.api.model.logic;

import com.mixfa.freq_wars.api.model.control.NetworkPacket;

import java.util.function.BiConsumer;
import java.util.function.BiFunction;

public interface BiFunctionToConsumer<T extends NetworkPacket, Out extends NetworkPacket> extends BiConsumer<T, Context>, BiFunction<T, Context, Out> {
    @Override
    default void accept(T t, Context context) {
        var result = apply(t, context);
        if (result != null)
            context.sink().accept(result);
    }
}