package com.mixfa.freq_wars.api.model;

public record PipeTransferResult(
        ResourceToken transfered,
        ResourceToken left
) {
}
