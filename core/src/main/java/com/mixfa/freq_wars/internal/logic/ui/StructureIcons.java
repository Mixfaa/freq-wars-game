package com.mixfa.freq_wars.internal.logic.ui;

import com.mixfa.freq_wars.api.network.StructureControl;
import com.mixfa.freq_wars.internal.logic.core.StructureDefinition;


import com.mixfa.freq_wars.api.core.GameConstants;
import com.mixfa.freq_wars.api.enumeration.StructureType;
import com.mixfa.freq_wars.internal.logic.inventory.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;

public final class StructureIcons {
    private StructureIcons() {}

    public static String icon(StructureType type) { return StructureDefinition.of(type).icon; }

    public static String name(StructureControlImpl node) {
        var type = node.structureType();
        if (type == StructureType.MINER) {
            var position = PositionComponent.mapper.get(node.entity());
            if (position != null && position.width > GameConstants.TILE_WIDTH)
                return StructureDefinition.BIG.icon + " " + node.name();
        }
        return icon(type) + " " + node.name();
    }
}
