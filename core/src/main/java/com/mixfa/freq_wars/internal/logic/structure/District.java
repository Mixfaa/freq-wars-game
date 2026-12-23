package com.mixfa.freq_wars.internal.logic.structure;

import com.mixfa.freq_wars.api.core.GameConstants;
import com.mixfa.freq_wars.api.enumeration.ResourceType;

import static com.mixfa.freq_wars.api.enumeration.ResourceType.*;

public enum District {
    EXCHANGE("West Exchange", -1, 0, RAW_TRAFFIC),
    GARRISON("North Garrison", 0, 1, EXECUTABLE_CODE),
    VAULT("East Vault", 1, 0, CRYPTO_HASH),
    ARCHIVE("South Archive", 0, -1, SEALED_IDENTITIES);

    public static final int RADIUS = 9;
    public final String title;
    public final int x, y;
    public final ResourceType ore;

    District(String title, int dx, int dy, ResourceType ore) {
        this.title = title;
        this.x = GameConstants.WORLD_WIDTH / 2 + dx * 42;
        this.y = GameConstants.WORLD_HEIGHT / 2 + dy * 42;
        this.ore = ore;
    }

    public static District at(int x, int y) {
        for (var district : values())
            if (Math.abs(x - district.x) <= RADIUS && Math.abs(y - district.y) <= RADIUS)
                return district;
        return null;
    }
}
