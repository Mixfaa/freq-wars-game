package com.mixfa.freq_wars.internal.logic.resource;


import com.mixfa.freq_wars.api.model.GameException;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.ResourceType;
import com.mixfa.freq_wars.internal.logic.core.TokenTable;
import org.jetbrains.annotations.NotNull;

import java.util.stream.Stream;


public record ResourceTokenImpl(long id) implements ResourceToken {
    public void checkConsumed() {
        if (consumed())
            throw new GameException("Can`t use consumed token");
    }

    @Override
    public ResourceType resourceType() {

        return TokenTable.getInstance()
                .getResourceType(id);
    }

    @Override
    public long amount() {
        return TokenTable.getInstance().getAmount(id);
    }

    @Override
    public int inventoryId() {
        return TokenTable.getInstance().getInventoryId(id);
    }

    @Override
    public ResourceToken take(long amount) {
        return TokenTable.getInstance().take(this, amount);
    }

    @Override
    public void drop(long amount) {
        if (amount <= 0) return;

        var currentAmount = this.amount();
        if (currentAmount < amount)
            TokenTable.getInstance().setAmount(id, currentAmount - amount);
    }

    @Override
    public void put(ResourceToken resourceToken) {
        TokenTable.getInstance().put(this, resourceToken);
    }

    @Override
    public boolean consumed() {
        return TokenTable.getInstance().getConsumed(id);
    }

    @Override
    public void consume() {
        checkConsumed();
        TokenTable.getInstance().setConsumed(id, true);
    }

    @NotNull
    @Override
    public String toString() {
        return String.format("ResourceToken[id=%d amount=%d type=%s]", id, amount(), resourceType().name());
    }
}