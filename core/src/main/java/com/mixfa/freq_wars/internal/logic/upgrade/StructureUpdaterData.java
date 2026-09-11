package com.mixfa.freq_wars.internal.logic.upgrade;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.enumeration.StructurePrice;

import java.util.function.Consumer;
import java.util.function.Predicate;

public record StructureUpdaterData(
        Predicate<Entity> filter,
        Consumer<Entity> updater,
        StructurePrice price
) {
}