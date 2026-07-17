package com.mixfa.freq_wars.internal.logic.core;


import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.model.GameException;
import com.mixfa.freq_wars.api.model.StructureType;

import java.util.Map;

public final class Flags {
    public static final int ENEMY_ENTITY = (1 << 0);
    public static final int PLAYER_ENTIY = (1 << 1);
    public static final int ROUTING_PART = (1 << 2);
    public static final int CLOUD_STORAGE = (1 << 3);
//
//    public static final class Struct {
//        public static final int MINER = (1 << 4);
//        public static final int PROCESSOR = (1 << 5);
//        public static final int TRANSMITTER = (1 << 6);
//        public static final int ROUTER = (1 << 7);
//        public static final int DEFENCE = (1 << 8);
//        public static final int OTHER = (1 << 9);
//    }
//
//    private static final EnumMap<StructureType, Integer> structureTypeMap = new EnumMap<>(StructureType.class);
//
//    static {
//        structureTypeMap.put(StructureType.CLOUD_STORAGE, Struct.CLOUD_STORAGE);
//        structureTypeMap.put(StructureType.MINER, Struct.MINER);
//        structureTypeMap.put(StructureType.PROCESSOR, Struct.PROCESSOR);
//        structureTypeMap.put(StructureType.TRANSMITTER, Struct.TRANSMITTER);
//        structureTypeMap.put(StructureType.ROUTER, Struct.ROUTER);
//        structureTypeMap.put(StructureType.DEFENCE, Struct.DEFENCE);
//        structureTypeMap.put(StructureType.OTHER, Struct.OTHER);
//    }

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
