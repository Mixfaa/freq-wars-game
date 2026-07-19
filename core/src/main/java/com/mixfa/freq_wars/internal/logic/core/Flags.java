package com.mixfa.freq_wars.internal.logic.core;


import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.model.GameException;
import com.mixfa.freq_wars.api.model.StructureType;

import java.util.Map;

public final class Flags {
    public static final int ENEMY_ENTITY = (1 << 0);
    public static final int PLAYER_ENTIY = (1 << 1);
    public static final int CLOUD_STORAGE = (1 << 3);

    private Flags() {
    }

    public static int flags(
            int... flag
    ) {
        int flags = 0;

        for (int mask : flag)
            flags = setFlag(flags, mask);

        return flags;
    }

    public static int setFlag(int flags, int flag) {
        flags |= flag;
        return flags;
    }

    public static int clearFlag(int flags, int flag) {
        flags &= ~flag;
        return flags;
    }

    public static boolean hasFlag(int flags, int flag) {
        return (flags & flag) != 0;
    }

    public static int toggleFlag(int flags, int flag) {
        flags ^= flag;
        return flags;
    }

    public static boolean isEnemy(Entity entity) {
        return hasFlag(entity.flags, ENEMY_ENTITY);
    }

    public static boolean isPlayerEntity(Entity entity) {
        return hasFlag(entity.flags, PLAYER_ENTIY);
    }

    public static boolean isPlayerOrEnemy(Entity entity) {
        return hasFlag(entity.flags, PLAYER_ENTIY) || hasFlag(entity.flags, ENEMY_ENTITY);
    }

//    public static StructureType getStructureType(Entity entity) {
//        var flags = entity.flags;
//
//        for (Map.Entry<StructureType, Integer> entry : structureTypeMap.entrySet()) {
//            var mask = entry.getValue();
//            if (hasFlag(flags, mask)) return entry.getKey();
//        }
//        throw new GameException("Entity is not structure");
//    }
}