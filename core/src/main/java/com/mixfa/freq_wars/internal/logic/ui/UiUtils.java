package com.mixfa.freq_wars.internal.logic.ui;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.enumeration.StructureType;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.events.GameEvent;
import com.mixfa.freq_wars.internal.logic.events.LogComponent;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.carrotsearch.hppc.ObjectLongHashMap;
import com.mixfa.freq_wars.api.core.GameConstants;
import com.mixfa.freq_wars.api.enumeration.NotificationType;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.internal.logic.ui.contextmenu.ProductionTreeTable;
import imgui.ImGui;
import imgui.ImVec4;
import imgui.flag.ImGuiCond;

import java.util.Map;
import java.util.Set;

public final class UiUtils {
    private UiUtils() {}

    public static void renderLog(Entity entity) {
        var entries = LogComponent.mapper.get(entity).entries();
        if (entries.isEmpty()) ImGui.textDisabled("No activity yet");
        ImGui.pushTextWrapPos(0);
        var structure = StructureComponent.mapper.get(entity);
        boolean miner = structure != null && structure.type == StructureType.MINER;
        for (var event : entries) {
            ImGui.textUnformatted(switch (event) {
                case GameEvent.Produced e -> (miner ? "Mined " : "Produced ") + e.amount() + " " + e.resource();
                case GameEvent.Burned e -> "Burned " + e.amount() + " " + e.resource() + " (inventory full)";
                default -> event.toString();
            });
        }
        ImGui.popTextWrapPos();
    }

    private static void resourceCell(ResourceType type) {
        String label = ProductionTreeTable.label(type);
        ImGui.textUnformatted(label);
        if (ImGui.isItemHovered()) ImGui.setTooltip(label + "\n" + type.getDescription());
    }

    public static void renderImGuiResourceTableAndPerSecond(String name, Set<Map.Entry<ResourceType, Long>> entrySet, int tickDuration) {
        renderImGuiResourceTableAndPerSecond(name, entrySet, tickDuration, 0);
    }

    public static void renderImGuiResourceTableAndPerSecond(String name, ObjectLongHashMap<ResourceType> map, int tickDuration, int tableFlags) {
        ImGui.text(name);
        if (!ImGui.beginTable(name, 3, tableFlags, 250.f, 0f)) return;
        ImGui.tableSetupColumn("Resource");
        ImGui.tableSetupColumn("Amount");
        ImGui.tableSetupColumn("Per sec");
        ImGui.tableHeadersRow();

        for (ResourceType type : ResourceType.VALUES) {
            var amount = map.get(type);
            if (amount == 0) continue;

            ImGui.tableNextRow();
            ImGui.tableSetColumnIndex(0);
            resourceCell(type);
            ImGui.tableSetColumnIndex(1);
            ImGui.text(String.valueOf(amount));
            ImGui.tableSetColumnIndex(2);
            ImGui.text(String.valueOf(((float) (amount) / ((float) tickDuration / GameConstants.TICKS_PER_SECOND))));
        }


        ImGui.endTable();
    }

    public static void renderImGuiResourceTableAndPerSecond(String name, Set<Map.Entry<ResourceType, Long>> entrySet, int tickDuration, int tableFlags) {
        ImGui.text(name);
        if (!ImGui.beginTable(name, 3, tableFlags, 250.f, 0f)) return;
        ImGui.tableSetupColumn("Resource");
        ImGui.tableSetupColumn("Amount");
        ImGui.tableSetupColumn("Per sec");
        ImGui.tableHeadersRow();

        for (Map.Entry<ResourceType, Long> entry : entrySet) {
            ImGui.tableNextRow();
            ImGui.tableSetColumnIndex(0);
            resourceCell(entry.getKey());
            ImGui.tableSetColumnIndex(1);
            ImGui.text(String.valueOf(entry.getValue()));
            ImGui.tableSetColumnIndex(2);
            ImGui.text(String.valueOf(((float) (entry.getValue()) / ((float) tickDuration / GameConstants.TICKS_PER_SECOND))));
        }

        ImGui.endTable();
    }

    public static void renderImGuiResourceTable(String name, Set<Map.Entry<ResourceType, Long>> entrySet) {
        if (!ImGui.beginTable(name, 2)) return;
        ImGui.tableSetupColumn("Resource");
        ImGui.tableSetupColumn("Amount");
        ImGui.tableHeadersRow();

        for (Map.Entry<ResourceType, Long> entry : entrySet) {
            ImGui.tableNextRow();
            ImGui.tableSetColumnIndex(0);
            resourceCell(entry.getKey());
            ImGui.tableSetColumnIndex(1);
            ImGui.text(String.valueOf(entry.getValue()));
        }

        ImGui.endTable();
    }

    public static void setNextWindowPosCenter() {
        ImGui.setNextWindowPos(
                Gdx.graphics.getWidth() / 2f,
                Gdx.graphics.getHeight() / 2f,
                ImGuiCond.Appearing,
                0.5f,
                0.5f
        );
    }

    public static int handleContextMenuKeys(
            int contextMenuOption,
            int contextMenuOptionsSize
    ) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.UP)) {
            if (--contextMenuOption < 0) contextMenuOption = contextMenuOptionsSize - 1;
        } else if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) {
            if (++contextMenuOption >= contextMenuOptionsSize) contextMenuOption = 0;
        } else if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE))
            return -1;

        return contextMenuOption;
    }

    private static final class NotificationColors {
        private static final ImVec4 GOOD_TYPE_COLOR = ImGui.colorConvertU32ToFloat4(0xFF39C44C);
        private static final ImVec4 BAD_TYPE_COLOR = ImGui.colorConvertU32ToFloat4(0xFF3030D7);
        private static final ImVec4 INFO_TYPE_COLOR = ImGui.colorConvertU32ToFloat4(0xFF30D7C0);
    }

    public static ImVec4 notificationTypeToColor(NotificationType type) {
        return switch (type) {
            case GOOD -> NotificationColors.GOOD_TYPE_COLOR;
            case BAD -> NotificationColors.BAD_TYPE_COLOR;
            case INFO -> NotificationColors.INFO_TYPE_COLOR;
        };
    }

}
