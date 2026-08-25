package com.mixfa.freq_wars.api.model.logic;

import com.mixfa.freq_wars.api.model.control.NetworkPacket;

import java.util.function.BiFunction;
import java.util.function.BiPredicate;

public final class InputStream<T extends NetworkPacket>
        implements ResourceTokenStreamV3<T, T> {

    @Override
    public T start(
            T input,
            Context context
    ) {
        return input;
    }

    @Override
    public ResourceTokenStreamV3<T, T> filter(
            BiPredicate<T, Context> predicate
    ) {
        return new ResourceTokenStreamV3Impl<>(
                this,
                new Step.FilterStep<>(predicate)
        );
    }

    @Override
    public <O extends NetworkPacket>
    ResourceTokenStreamV3<T, O> cast(Class<O> clazz) {
        return new ResourceTokenStreamV3Impl<>(
                this,
                new Step.CastStep<>(clazz)
        );
    }

    @Override
    public <O extends NetworkPacket>
    ResourceTokenStreamV3<T, O> modify(
            BiFunction<T, Context, O> modifier
    ) {
        return new ResourceTokenStreamV3Impl<>(
                this,
                new Step.ModifyStep<>(modifier)
        );
    }
}