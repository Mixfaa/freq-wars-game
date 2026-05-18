package com.mixfa.freq_wars.internal.logic.model;

import com.mixfa.freq_wars.api.model.ResourceToken;

import java.util.function.BiConsumer;

public record TransferRequest(
        ResourceToken token,
        int targetInventory,
        BiConsumer<ResourceToken, ResourceToken> onFinish
) {
}
