package com.mixfa.freq_wars.internal.logic.model;

import com.mixfa.freq_wars.api.model.PipeTransferResult;
import com.mixfa.freq_wars.api.model.ResourceToken;

import java.util.function.Consumer;

public record TransferRequest(
        ResourceToken token,
        int targetInventory,
        Consumer<PipeTransferResult> onFinish
) {
}
