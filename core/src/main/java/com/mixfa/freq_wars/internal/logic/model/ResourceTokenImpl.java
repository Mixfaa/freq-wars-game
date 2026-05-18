package com.mixfa.freq_wars.internal.logic.model;

import com.badlogic.gdx.utils.Pool;
import com.mixfa.freq_wars.api.model.Consumable;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.ResourceType;
import com.mixfa.freq_wars.internal.utils.Pools;
import com.mixfa.freq_wars.internal.utils.Security;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(fluent = true)
public final class ResourceTokenImpl extends Consumable.BasicImpl implements ResourceToken, Pool.Poolable {
    private long amount;
    private ResourceType resourceType;
    private int version;
    private int inventoryId;

    private ResourceTokenImpl(long amount, ResourceType resourceType, int version, int inventoryId) {
        this.amount = amount;
        this.resourceType = resourceType;
        this.version = version;
        this.inventoryId = inventoryId;
    }

    public ResourceTokenImpl setup(long amount, ResourceType resourceType, int version, int inventoryId) {
        this.amount = amount;
        this.resourceType = resourceType;
        this.version = version;
        this.inventoryId = inventoryId;
        this.consumed = false;
        return this;
    }

    public static ResourceTokenImpl create(long amount, ResourceType resourceType, int version, int inventoryId) {
        return new ResourceTokenImpl(amount, resourceType, version, inventoryId);
    }

    @Override
    public void reset() {
        amount = 0;
        resourceType = null;
        consumed = true;
    }

    @Override
    public ResourceTokenImpl take(long amount) {
        assert this.amount >= amount;

        if (this.amount == amount)
            return this;

        this.amount -= amount;

        return Pools.oreTokenPool().obtain().setup(amount, resourceType, 0, inventoryId);
    }

    @Override
    public ResourceTokenImpl split(float ratio) {
        assert ratio > 0 && ratio <= 1;

        return take((long) (amount * ratio));
    }

    @Override
    public void put(ResourceToken resourceToken) {
        assert resourceToken.resourceType() == this.resourceType;
        Security.useOreToken(resourceToken, oreTokenImpl -> this.amount += oreTokenImpl.amount);
    }
}
