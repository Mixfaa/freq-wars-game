package com.mixfa.freq_wars.internal.logic.ui;

import com.mixfa.freq_wars.internal.logic.core.StructureDefinition;

final class Construction {
    private Construction() {}

    static String caption(StructureDefinition item) { return item.icon + " Build " + item.label; }

    static String keywords(StructureDefinition item) {
        return item.category.label + " add " + item.structure.name().replace('_', ' ')
                + switch (item) {
                    case BIG -> " bigminer";
                    case ROUTER -> " structure";
                    case PORTABLE -> " portable_jammer";
                    default -> "";
                }
                + (item.powerEquipment() ? " power electricity generator grid" : "")
                + (item.research == null ? "" : " " + item.research.title);
    }
}
