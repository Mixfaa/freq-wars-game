package com.mixfa.freq_wars.api.utils;

import com.mixfa.freq_wars.api.model.ResourceToken;

public final class Combiner {
    private Combiner() {}

    public static ResourceToken combine(ResourceToken ...tokens) {
        assert tokens.length > 0;
        var first = tokens[0];

        for (int i = 1; i < tokens.length; i++)
            first.put(tokens[i]);

        return first;
    }
}