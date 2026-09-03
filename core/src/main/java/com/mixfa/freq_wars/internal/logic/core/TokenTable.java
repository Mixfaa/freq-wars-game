package com.mixfa.freq_wars.internal.logic.core;


import com.badlogic.gdx.utils.DefaultPool;
import com.badlogic.gdx.utils.Pool;
import com.carrotsearch.hppc.LongStack;
import com.mixfa.freq_wars.api.model.GameException;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.ResourceType;
import com.mixfa.freq_wars.internal.logic.resource.ResourceTokenImpl;

import java.lang.foreign.Arena;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.VarHandle;

public class TokenTable {
    private static final int TOTAL_ELEMENTS = 10_000_000;
    private final Arena arena = Arena.ofAuto();

    private final MemoryLayout elementLayout = MemoryLayout.structLayout(
            ValueLayout.JAVA_LONG.withName("amount"),
            ValueLayout.JAVA_INT.withName("inventoryId"),
            ValueLayout.JAVA_CHAR.withName("resourceType"),
            ValueLayout.JAVA_CHAR.withName("consumed")
    );

    private final VarHandle amountVH = elementLayout.varHandle(MemoryLayout.PathElement.groupElement("amount"));
    private final VarHandle inventoryIdVH = elementLayout.varHandle(MemoryLayout.PathElement.groupElement("inventoryId"));
    private final VarHandle resourceTypeVH = elementLayout.varHandle(MemoryLayout.PathElement.groupElement("resourceType"));
    private final VarHandle consumedVH = elementLayout.varHandle(MemoryLayout.PathElement.groupElement("consumed"));

    private final long layoutSize = elementLayout.byteSize();
    private final MemorySegment segment = arena.allocate(elementLayout, TOTAL_ELEMENTS);

    private long idCounter = 0;
    private final LongStack consumedTokensIds = new LongStack();

    private final Pool<ResourceTokenImpl> resourceTokenPool = new DefaultPool<>(() -> new ResourceTokenImpl(0));

    public ResourceToken createToken(ResourceType resourceType, int inventoryId, long amount) {
        assert amount > 0;
        var id = Long.MIN_VALUE;
        if (!consumedTokensIds.isEmpty()) {
            id = consumedTokensIds.pop();
        } else if (idCounter >= TOTAL_ELEMENTS) {
            for (int i = 0; i < TOTAL_ELEMENTS; i++) {
                if (!getConsumed(i)) continue;
                id = i;
                break;
            }
            if (id == Long.MIN_VALUE)
                throw new IllegalStateException("No token memory left");
        } else {
            id = idCounter++;
        }

        setToken(id, amount, inventoryId, (char) resourceType.ordinal(), (char) 0);
        return resourceTokenPool.obtain().setup(id);
    }

    public ResourceToken take(ResourceToken token, long amount) {
        assert amount > 0;
        if (!(token instanceof ResourceTokenImpl impl))
            throw new IllegalStateException("Token must be instance of ResourceTokenImpl");

        var id = impl.id();

        var consumed = getConsumed(id);
        var tokenAmount = getAmount(id);

        if (consumed)
            throw new GameException("Token is already consumed");
        if (tokenAmount < amount)
            amount = tokenAmount;

        var newAmount = tokenAmount - amount;
        if (newAmount == 0)
            setConsumed(id, true, impl);
        else
            setAmount(id, newAmount);

        var inventoryId = getInventoryId(id);
        var resourceType = getResourceType(id);

        return createToken(resourceType, inventoryId, amount);
    }

    public void put(ResourceToken token, ResourceToken other) {
        if (!(token instanceof ResourceTokenImpl tokenImpl) || !(other instanceof ResourceTokenImpl otherImpl))
            throw new IllegalStateException("Token must be instance of ResourceTokenImpl");

        var tokenId = tokenImpl.id();
        var otherTokenId = otherImpl.id();

        if (token.resourceType() != other.resourceType())
            throw new GameException("Token must have same resource type");

        if (getConsumed(tokenId) || getConsumed(otherTokenId)) throw new GameException("Token is already consumed");

        other.consume();

        var tokenAmount = getAmount(tokenId);
        var otherAmount = getAmount(otherTokenId);

        setAmount(tokenId, tokenAmount + otherAmount);
        setAmount(otherTokenId, 0);
    }

    public void setToken(long index, long amount, int inventoryId, char resourceType, char consumed) {
        long offset = index * layoutSize;

        amountVH.set(segment, offset, amount);
        inventoryIdVH.set(segment, offset, inventoryId);
        resourceTypeVH.set(segment, offset, resourceType);
        consumedVH.set(segment, offset, consumed);
    }

    public void setAmount(long index, long amount) {
        amountVH.set(segment, index * layoutSize, amount);
    }

    public void setConsumed(long index, boolean consumed, ResourceTokenImpl token) {
        consumedVH.set(segment, index * layoutSize, (char) (consumed ? 1 : 0));

        if (consumed)
        {
            consumedTokensIds.push(index);
            resourceTokenPool.free(token);
        }
    }

    public long getAmount(long index) {
        return (long) amountVH.get(segment, index * layoutSize);
    }

    public int getInventoryId(long index) {
        return (int) inventoryIdVH.get(segment, index * layoutSize);
    }

    public void setInventoryId(long index, int inventoryId) {
        inventoryIdVH.set(segment, index * layoutSize, inventoryId);
    }

    public ResourceType getResourceType(long index) {
        return ResourceType.values()[((char) resourceTypeVH.get(segment, index * layoutSize))];
    }

    public boolean getConsumed(long index) {
        return ((char) consumedVH.get(segment, index * layoutSize)) == 1;
    }

    private TokenTable() {
    }

    private static final TokenTable INSTANCE = new TokenTable();

    public static TokenTable getInstance() {
        return INSTANCE;
    }

}