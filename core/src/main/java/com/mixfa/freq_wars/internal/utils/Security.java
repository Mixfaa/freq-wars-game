package com.mixfa.freq_wars.internal.utils;

import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.internal.logic.model.ResourceTokenHandle;
import com.mixfa.freq_wars.internal.logic.model.ResourceTokenImpl;

import java.util.function.Consumer;

public class Security {
    private Security() {
    }

    public static void useOreToken(ResourceToken resourceToken, Consumer<ResourceTokenImpl> consumer) {
        if (resourceToken.consumed() || !(resourceToken instanceof ResourceTokenHandle oreTokenHandle))
            throw new RuntimeException("Invalid resource token");
        consumer.accept(oreTokenHandle.getOreToken());

        Pools.oreTokenHandlePool().free(oreTokenHandle);
    }
}
