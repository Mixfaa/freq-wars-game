package com.mixfa.freq_wars.internal.utils;

import com.badlogic.gdx.utils.Pool;
import com.mixfa.freq_wars.api.model.ResourceType;
import com.mixfa.freq_wars.internal.logic.model.ResourceTokenHandle;
import com.mixfa.freq_wars.internal.logic.model.ResourceTokenImpl;

import java.util.Random;

public class Pools {
    private static final Random random = new Random();

    public static int randomInt() {
        return random.nextInt();
    }

    private static final Pool<ResourceTokenImpl> oreTokenPool = new Pool<>() {
        @Override
        protected ResourceTokenImpl newObject() {
            return ResourceTokenImpl.create(0, ResourceType.ORE_ALPHA, randomInt(), 0);
        }
    };

    private static final Pool<ResourceTokenHandle> oreTokenHandlePool = new Pool<>() {
        @Override
        protected ResourceTokenHandle newObject() {
            var version = randomInt();
            return new ResourceTokenHandle(
                    oreTokenPool.obtain().version(version),
                    version
            );
        }
    };

    public static Pool<ResourceTokenImpl> oreTokenPool() {
        return oreTokenPool;
    }

    public static Pool<ResourceTokenHandle> oreTokenHandlePool() {
        return oreTokenHandlePool;
    }

    private Pools() {

    }
}
