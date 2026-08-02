package com.mixfa.freq_wars.internal.logic.core.function;

import com.mixfa.freq_wars.api.model.FrequencyFunction;
import lombok.Getter;
import lombok.experimental.Accessors;

@Accessors(fluent = true)
public final class FrequencyFunctions {
    private FrequencyFunctions() {
    }

    @Getter
    private static final FrequencyFunction miner = FrequencyFunction.SinFreqFunction.getInstance();
    @Getter
    private static final FrequencyFunction processor = FrequencyFunction.SinFreqFunction.getInstance();
    @Getter
    private static final FrequencyFunction structure = FrequencyFunction.SinFreqFunction.getInstance();

}