package com.mixfa.freq_wars.internal.logic.core;

import com.carrotsearch.hppc.IntStack;
import lombok.Getter;
import lombok.experimental.Accessors;

@Accessors(fluent = true)
public class SeqIdGenerator {
    private final IntStack freeIds = new IntStack();
    public int idSequence = 1;

    public int nextId() {
        return freeIds.isEmpty() ? ++idSequence : freeIds.pop();
    }

    public void recover(int idSequence) {
        freeIds.clear();
        this.idSequence = idSequence;
    }

    @Getter
    private static final SeqIdGenerator entityIdGenerator = new SeqIdGenerator();
}