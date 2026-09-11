package com.mixfa.freq_wars.api.utils;

import com.mixfa.freq_wars.api.model.ResourceToken;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class Splitter {
    private Splitter() {
    }

    public static List<ResourceToken> splitEven(
            ResourceToken token,
            int parts
    ) {
        var list = new ArrayList<ResourceToken>(parts);
        splitEven(token, parts, list::add);
        return list;
    }

    public static void splitEven(
            ResourceToken token,
            int parts,
            Consumer<ResourceToken> handler
    ) {
        assert parts != 0;
        var partAmount = (long) Math.floor((double) token.amount() / parts);

        for (int i = 0; i < parts - 1; i++)
            handler.accept(token.take(partAmount));

        handler.accept(token);
    }
}