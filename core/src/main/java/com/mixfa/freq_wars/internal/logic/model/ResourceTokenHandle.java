package com.mixfa.freq_wars.internal.logic.model;

import com.badlogic.gdx.utils.Pool;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.ResourceType;
import com.mixfa.freq_wars.internal.utils.Pools;
import lombok.Getter;

@Getter
public class ResourceTokenHandle implements ResourceToken, Pool.Poolable {
    private ResourceTokenImpl oreToken;
    private int version;

    public ResourceTokenHandle(ResourceTokenImpl oreToken, int version) {
        this.oreToken = oreToken;
        this.version = version;
    }

    public ResourceTokenHandle setup(long amount, ResourceType resourceType, int inventoryId) {
        var version = Pools.randomInt();
        oreToken = Pools.oreTokenPool().obtain().setup(amount, resourceType, version, inventoryId);
        this.version = version;

        return this;
    }

    public ResourceTokenHandle setup(ResourceTokenImpl oreToken) {
        this.version = Pools.randomInt();
        this.oreToken = oreToken.version(version);

        return this;
    }

    private void checkVersion() {
        if (this.version != oreToken.version()) throw new RuntimeException();
    }

    @Override
    public ResourceType resourceType() {
        return oreToken.resourceType();
    }

    @Override
    public long amount() {
        return oreToken.amount();
    }

    @Override
    public int inventoryId() {
        return oreToken.inventoryId();
    }

    @Override
    public ResourceToken take(long amount) {
        checkVersion();
        return Pools.oreTokenHandlePool().obtain()
                .setup(oreToken.take(amount));
    }

    @Override
    public ResourceToken split(float ratio) {
        checkVersion();
        return oreToken.split(ratio);
    }

    @Override
    public void put(ResourceToken resourceToken) {
        checkVersion();
        this.oreToken.put(resourceToken);
    }

    @Override
    public boolean consumed() {
        checkVersion();
        return oreToken.consumed();
    }

    @Override
    public void consume() {
        checkVersion();
        oreToken.consume();
    }

    @Override
    public void reset() {
        this.oreToken.reset();
        this.version = 0;

        Pools.oreTokenPool().free(this.oreToken);
    }
}
