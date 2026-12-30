package com.mixfa.freq_wars.internal.logic.ui;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.core.GameConstants;
import com.mixfa.freq_wars.api.enumeration.StructureType;
import com.mixfa.freq_wars.api.network.StructureControl;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.core.StructureDefinition;
import com.mixfa.freq_wars.internal.logic.group.component.NameComponent;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.structure.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;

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

    /** Plain-text structure name (and type label when distinct) for notifications, errors and logs. */
    public static String textName(Entity entity) {
        if (entity == null) return null;
        var nameCmp = NameComponent.mapper.get(entity);
        var structCmp = StructureComponent.mapper.get(entity);
        String name = nameCmp != null && nameCmp.name != null && !nameCmp.name.isBlank()
                ? nameCmp.name.trim() : null;
        String typeLabel = null;
        if (structCmp != null) {
            var pos = PositionComponent.mapper.get(entity);
            typeLabel = structCmp.type == StructureType.MINER && pos != null && pos.width > GameConstants.TILE_WIDTH
                    ? StructureDefinition.BIG.label
                    : StructureDefinition.of(structCmp.type).label;
        }
        if (name != null && typeLabel != null)
            return name.equalsIgnoreCase(typeLabel) ? name : name + " (" + typeLabel + ")";
        if (name != null) return name;
        if (typeLabel != null) return typeLabel;
        int id = Flags.extractId(entity.flags);
        return id > 0 ? "Structure #" + id : null;
    }

    /** Plain-text structure name for an API StructureControl reference. */
    public static String textName(StructureControl control) {
        if (control == null) return null;
        if (control instanceof StructureControlImpl impl) return textName(impl.entity);
        String name = control.name() != null && !control.name().isBlank() ? control.name().trim() : null;
        String typeLabel = control.structureType() != null ? StructureDefinition.of(control.structureType()).label : null;
        if (name != null && typeLabel != null)
            return name.equalsIgnoreCase(typeLabel) ? name : name + " (" + typeLabel + ")";
        if (name != null) return name;
        if (typeLabel != null) return typeLabel;
        return control.id() > 0 ? "Structure #" + control.id() : null;
    }
}
