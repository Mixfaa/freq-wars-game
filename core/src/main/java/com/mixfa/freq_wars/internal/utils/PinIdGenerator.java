package com.mixfa.freq_wars.internal.utils;

public final class PinIdGenerator {
    private PinIdGenerator() {}
    // Маркеры типов, чтобы ID пустых и занятых пинов никогда не пересекались
    private static final long TYPE_CONNECTED_IN  = 1L << 48;
    private static final long TYPE_EMPTY         = 2L << 48;
    private static final long TYPE_LINK          = 3L << 48;
    private static final long TYPE_CONNECTED_OUT = 4L << 48;

    public static long makeInputAttributeId(int ownerNodeId, int sourceNodeId) {
        long owner = ownerNodeId & 0xFFFFL;
        long source = sourceNodeId & 0xFFFFL;
        return TYPE_CONNECTED_IN | (owner << 16) | source;
    }

    public static long makeOutputAttributeId(int ownerNodeId, int targetNodeId) {
        long owner = ownerNodeId & 0xFFFFL;
        long target = targetNodeId & 0xFFFFL;
        return TYPE_CONNECTED_OUT | (owner << 16) | target;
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

    public static boolean isEmptyPin(long pinId) {
        return (pinId & (0xFFFFL << 48)) == TYPE_EMPTY;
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

    /**
     * 3. Создание направленного ID для провода (Link: from -> to)
     */
    public static long makeDirectedLinkId(int fromNodeId, int toNodeId) {
        long from = fromNodeId & 0xFFFFL;
        long to = toNodeId & 0xFFFFL;
        return TYPE_LINK | (from << 16) | to;
    }

    public static int extractFromNodeFromLink(long linkId) {
        return (int) ((linkId >> 16) & 0xFFFFL);
    }

    public static int extractToNodeFromLink(long linkId) {
        return (int) (linkId & 0xFFFFL);
    }
}
