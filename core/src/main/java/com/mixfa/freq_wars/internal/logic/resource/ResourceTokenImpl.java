package com.mixfa.freq_wars.internal.logic.resource;

import com.google.common.graph.Network;
import com.mixfa.freq_wars.api.GameException;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.model.NetworkPacket;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.RoutedResourceToken;
import com.mixfa.freq_wars.api.model.WrappedNetworkPacket;
import com.mixfa.freq_wars.internal.logic.core.TokenTable;
import lombok.Getter;
import lombok.experimental.Accessors;

@Accessors(fluent = true)
public final class ResourceTokenImpl implements ResourceToken {
    private final TokenTable owner;
    @Getter private final long id;
    @Getter private final ResourceType resourceType;
    @Getter private int inventoryId;
    @Getter private long amount;
    @Getter private boolean consumed;

    public ResourceTokenImpl(TokenTable owner, long id, ResourceType resourceType, int inventoryId, long amount) {
        this.owner = owner;
        this.id = id;
        this.resourceType = resourceType;
        this.inventoryId = inventoryId;
        this.amount = amount;
    }

    public static ResourceTokenImpl unwrap(ResourceToken token) {
        NetworkPacket packet = token;
        while (packet instanceof WrappedNetworkPacket<?> routed)
            packet = routed.networkPacket();
        if (packet instanceof ResourceTokenImpl impl) return impl;
        throw new GameException("Token substitution detected");
    }

    public void checkConsumed() {
        if (consumed) throw new GameException("Cannot use a consumed token");
    }

    public void transferTo(int inventoryId) {
        checkConsumed();
        this.inventoryId = inventoryId;
    }

    @Override
    public ResourceToken take(long requested) {
        checkConsumed();
        long taken = Math.min(amount, requested);
        var result = owner.createToken(resourceType, inventoryId, taken);
        drop(taken);
        return result;
    }

    @Override
    public void drop(long dropped) {
        checkConsumed();
        if (dropped <= 0) return;
        if (dropped >= amount) consume();
        else amount -= dropped;
    }

    @Override
    public void put(ResourceToken other) {
        checkConsumed();
        var incoming = owner.requireOwned(other);
        if (incoming == this || incoming.resourceType() != resourceType)
            throw new GameException("Expected a different token of the same resource type");
        amount = Math.addExact(amount, incoming.amount());
        incoming.consume();
    }

    @Override
    public void consume() {
        checkConsumed();
        owner.release(this);
        consumed = true;
    }

    @Override
    public String toString() {
        return "ResourceToken[id=" + id + " amount=" + amount + " type=" + resourceType + "]";
    }
}
