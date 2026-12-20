package com.mixfa.freq_wars.api.utils;

import com.mixfa.freq_wars.api.model.ResourceToken;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class Splitter {
    private Splitter() {
    }

    /** Produce at most one non-empty part per resource unit. The last part keeps the remainder. */
    public static List<ResourceToken> splitEven(
            ResourceToken token,
            int parts
    ) {
        var list = new ArrayList<ResourceToken>((int) Math.min(token.amount(), parts));
        splitEven(token, parts, list::add);
        return list;
    }

    public static void splitEven(
            ResourceToken token,
            int parts,
            Consumer<ResourceToken> handler
    ) {
        if (parts <= 0) throw new IllegalArgumentException("Part count must be positive");
        if (token.consumed() || token.amount() <= 0) throw new IllegalArgumentException("Expected a live token");
        parts = (int) Math.min(token.amount(), parts);
        long partAmount = token.amount() / parts;

        for (int i = 0; i < parts - 1; i++)
            handler.accept(token.take(partAmount));

        handler.accept(token);
    }
}