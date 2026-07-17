package com.mixfa.freq_wars.internal.logic.resource;


import com.mixfa.freq_wars.internal.logic.core.TokenTable;
import com.mixfa.freq_wars.api.model.GameException;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.ResourceType;


public record ResourceTokenImpl(long id) implements ResourceToken {
    private void checkConsumed() {
        if (consumed())
            throw new GameException("Can`t use consumed token");
    }
    @Override
    public ResourceType resourceType() {
        checkConsumed();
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
        checkConsumed();
        return TokenTable.getInstance().take(this, amount);
    }

    @Override
    public void put(ResourceToken resourceToken) {
        checkConsumed();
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
}
