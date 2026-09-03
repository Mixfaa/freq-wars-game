package com.mixfa.freq_wars.internal.logic.resource;


import com.badlogic.gdx.utils.Pool;
import com.mixfa.freq_wars.api.model.GameException;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.ResourceType;
import com.mixfa.freq_wars.internal.logic.core.TokenTable;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;


public final class ResourceTokenImpl implements ResourceToken, Pool.Poolable {
    private long id;

    public ResourceTokenImpl(long id) {
        this.id = id;
    }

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
        var newAmount = currentAmount - amount;
        if (newAmount < 0) {
            consume();
            return;
        }

        TokenTable.getInstance().setAmount(id, newAmount);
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
        TokenTable.getInstance().setConsumed(id, true, this);
    }

    @NotNull
    @Override
    public String toString() {
        return String.format("ResourceToken[id=%d amount=%d type=%s]", id, amount(), resourceType().name());
    }

    @Override
    public long id() {
        return id;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (ResourceTokenImpl) obj;
        return this.id == that.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    public ResourceTokenImpl setup(long id) {
        this.id = id;
        return this;
    }

    @Override
    public void reset() {
        this.id = 0;
    }
}