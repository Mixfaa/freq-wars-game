package com.mixfa.freq_wars.internal.logic.core.function;

import com.mixfa.freq_wars.api.model.FrequencyFunction;
import lombok.Getter;
import lombok.experimental.Accessors;

@Accessors(fluent = true)
public final class FrequencyFunctions {
    private FrequencyFunctions() {
    }

    @Getter
    private static final FrequencyFunction miner = (x) -> (float) Math.sin(x / 4);
    @Getter
    private static final FrequencyFunction processor = (x) -> (float) Math.floor(x / 2);
    @Getter
    private static final FrequencyFunction structure = (x) -> (float) Math.floor(x);

}