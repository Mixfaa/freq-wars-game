package com.mixfa.freq_wars.internal.utils;

public final class PinIdGenerator {
    private PinIdGenerator() {}
    // Маркеры типов, чтобы ID пустых и занятых пинов никогда не пересекались
    private static final long TYPE_CONNECTED = 1L << 48;
    private static final long TYPE_EMPTY     = 2L << 48;

    /**
     * 1. Создание ID для занятого пина (Связь между двумя нодами)
     */
    public static long makeAttributeId(int ownerNodeId, int targetNodeId) {
        // & 0xFFFFL отрезает всё лишнее, гарантируя, что берется ровно 2 байта (16 бит)
        long owner = ownerNodeId & 0xFFFFL;
        long target = targetNodeId & 0xFFFFL;

        // Упаковываем: [ТИП] + [2 байта Владелец] + [2 байта Цель]
        // Сдвигаем владельца на 16 бит влево, чтобы освободить место для цели
        return TYPE_CONNECTED | (owner << 16) | target;
    }

    /**
     * 2. Создание ID для пустого пина со слотом
     * (ID ноды надежно "зашифрован" внутри числа)
     */
    public static long makeEmptyPinId(int nodeId, int slotIndex) {
        long owner = nodeId & 0xFFFFL;
        long slot = slotIndex & 0xFFFFL; // Слот тоже ограничим 2 байтами

        // Упаковываем: [ТИП] + [2 байта Слот] + [2 байта Владелец]
        return TYPE_EMPTY | (slot << 16) | owner;
    }

    // Достаем ID ноды из пустого пина
    public static int extractNodeIdFromEmptyPin(long emptyPinId) {
        // Накладываем маску 0xFFFF, чтобы прочитать только самые правые 2 байта
        return (int) (emptyPinId & 0xFFFFL);
    }

    // Достаем номер слота из пустого пина
    public static int extractSlotFromEmptyPin(long emptyPinId) {
        // Сдвигаем число обратно на 16 бит вправо и читаем 2 байта
        return (int) ((emptyPinId >> 16) & 0xFFFFL);
    }

    // Достаем ID целевой ноды из занятого пина
    public static int extractTargetIdFromAttribute(long attributeId) {
        return (int) (attributeId & 0xFFFFL);
    }

    // Достаем ID ноды-владельца из занятого пина
    public static int extractOwnerIdFromAttribute(long attributeId) {
        return (int) ((attributeId >> 16) & 0xFFFFL);
    }

    private static final long TYPE_LINK = 3L << 48;

    /**
     * 3. Создание ID для провода (Link)
     */
    public static long makeLinkId(int nodeAId, int nodeBId) {
        long a = nodeAId & 0xFFFFL;
        long b = nodeBId & 0xFFFFL;

        // Сортируем, чтобы связь (A, B) и (B, A) давала идентичный ID
        long first = Math.min(a, b);
        long second = Math.max(a, b);

        // Упаковываем: [ТИП] + [2 байта Меньшая нода] + [2 байта Большая нода]
        return TYPE_LINK | (first << 16) | second;
    }

    /**
     * Распаковка: Достаем ID первой (меньшей) ноды из Link ID
     */
    public static int extractFirstNodeFromLink(long linkId) {
        // Сдвигаем на 16 бит вправо и накладываем маску на 2 байта
        return (int) ((linkId >> 16) & 0xFFFFL);
    }

    /**
     * Распаковка: Достаем ID второй (большей) ноды из Link ID
     */
    public static int extractSecondNodeFromLink(long linkId) {
        // Просто берем самые младшие 2 байта
        return (int) (linkId & 0xFFFFL);
    }
}
