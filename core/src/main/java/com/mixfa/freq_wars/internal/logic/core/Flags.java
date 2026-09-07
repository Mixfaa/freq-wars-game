package com.mixfa.freq_wars.internal.logic.core;


import com.badlogic.ashley.core.Entity;

public final class Flags {
    // --- БИТОВАЯ СТРУКТУРА (32 бита) ---
    // [ 24 бита под ID ] [ 8 бит под Флаги ]

    // --- ФЛАГИ (Только от 1 << 0 до 1 << 7) ---
    public static final int ENEMY_ENTITY = (1 << 0); // 1
    public static final int PLAYER_ENTITY = (1 << 1); // 2
    public static final int CLOUD_STORAGE = (1 << 2); // 4 (Поправил пропуск)
    public static final int SERIALIZABLE = (1 << 3); // 8
    public static final int DESERIALIZATION = (1 << 5);
    public static final int STATIC_ENTITY = (1 << 6);
    // Место еще для 4 флагов: (1<<4), (1<<5), (1<<6), (1<<7)

    // --- МАСКИ И СДВИГИ ---
    // Маска для изоляции 8 младших битов (00000000...11111111)
    private static final int FLAGS_MASK = 0xFF;

    // На сколько битов нужно сдвинуть число, чтобы добраться до ID
    private static final int ID_SHIFT = 8;

    // Максимально допустимый ID в 24 битах (16 777 215)
    public static final int MAX_ID = 0xFFFFFF;

    private Flags() {
    }

    public static int extractId(int packedData) {
        // Беззнаковый сдвиг вправо уничтожает флаги и опускает ID на младшие биты
        return packedData >>> ID_SHIFT;
    }

    /**
     * Устанавливает ID, сохраняя текущие флаги нетронутыми.
     */
    public static int setId(int packedData, int id) {
        if (id < 0 || id > MAX_ID) {
            throw new IllegalArgumentException("ID out of bounds. Must be 0 - " + MAX_ID);
        }

        return (packedData & FLAGS_MASK) | (id << ID_SHIFT);
    }

    public static int flags(int... flag) {
        int result = 0;
        for (int mask : flag) {
            result = setFlag(result, mask);
        }
        return result;
    }

    public static int setFlag(int packedData, int flag) {
        return packedData | flag;
    }

    public static int clearFlag(int packedData, int flag) {
        return packedData & ~flag;
    }

    public static boolean hasFlag(int packedData, int flag) {
        return (packedData & flag) != 0;
    }

    public static int toggleFlag(int packedData, int flag) {
        return packedData ^ flag;
    }

    public static boolean isEnemy(Entity entity) {
        return hasFlag(entity.flags, ENEMY_ENTITY);
    }

    public static boolean isPlayerEntity(Entity entity) {
        return hasFlag(entity.flags, PLAYER_ENTITY);
    }

    public static boolean isPlayerOrEnemy(Entity entity) {
        return hasFlag(entity.flags, PLAYER_ENTITY) || hasFlag(entity.flags, ENEMY_ENTITY);
    }

    public static boolean isSerializable(Entity entity) {
        return hasFlag(entity.flags, SERIALIZABLE);
    }
}