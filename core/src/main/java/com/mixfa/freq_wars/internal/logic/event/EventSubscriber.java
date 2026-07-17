package com.mixfa.freq_wars.internal.logic.event;

import com.mixfa.freq_wars.api.model.ResourceToken;


public sealed interface EventSubscriber {
    non-sealed interface OnResourceMoved extends EventSubscriber {
        void onResourceMoved(
                int inventoryFromId,
                int inventoryToId,
                ResourceToken token
        );
    }
}
