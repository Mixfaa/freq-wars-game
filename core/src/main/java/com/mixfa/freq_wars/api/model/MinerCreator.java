package com.mixfa.freq_wars.api.model;

public interface MinerCreator<T extends Structure> {
    T create(Inventory inventory);
}
