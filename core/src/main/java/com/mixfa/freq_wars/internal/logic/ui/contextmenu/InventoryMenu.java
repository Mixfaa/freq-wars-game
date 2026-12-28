package com.mixfa.freq_wars.internal.logic.ui.contextmenu;

import com.mixfa.freq_wars.internal.logic.ui.UiUtils;
import com.mixfa.freq_wars.internal.logic.ui.EscapeKeyInput;

import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.mixfa.freq_wars.api.GameException;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.internal.logic.player.PlayerSystem;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.ui.StructureIcons;
import com.mixfa.freq_wars.internal.logic.ui.SystemsContainer;
import imgui.ImGui;
import imgui.flag.ImGuiTableColumnFlags;
import imgui.flag.ImGuiTableFlags;
import imgui.flag.ImGuiWindowFlags;
import imgui.type.ImBoolean;
import imgui.type.ImInt;

public final class InventoryMenu implements RenderableMenu {
    private final SystemsContainer sc;
    private final PlayerSystem player;
    private final int x, y;
    private final ImInt amount = new ImInt(1);
    private final ImBoolean all = new ImBoolean(false);
    private String error;

    public InventoryMenu(SystemsContainer sc, int x, int y) {
        this.sc = sc;
        this.player = sc.mapSystem().getEngine().getSystem(PlayerSystem.class);
        this.x = x;
        this.y = y;
    }

    @Override
    public boolean render() {
        var entity = sc.mapSystem().findEntity(x, y, StructureComponent.mapper::has);
        var structure = entity == null ? null : StructureComponent.mapper.get(entity);
        boolean nearby = entity != null && player.inTransferRange(entity);
        long space = structure == null ? 0 : structure.structControl.freeInventorySpace();

        UiUtils.setNextWindowPosCenter();
        ImGui.setNextWindowSize(Math.min(690, Gdx.graphics.getWidth() - 24), Math.min(490, Gdx.graphics.getHeight() - 24));
        ImGui.begin("Player inventory", ImGuiWindowFlags.NoCollapse);
        boolean close = ImGui.button("Close [Esc]") || EscapeKeyInput.consumePress();
        ImGui.sameLine();
        if (structure == null) {
            ImGui.textWrapped("Select a structure on the map and press I to transfer resources.");
        } else {
            ImGui.textWrapped(StructureIcons.name(structure.structControl) + "  (" + x + ", " + y + ")    "
                    + space + " free / " + structure.inventoryLimit);
            if (!nearby)
                ImGui.textColored(255, 165, 90, 255, "Move closer than five tiles to transfer.");
            else if (space == 0)
                ImGui.textDisabled("Structure full. Take resources to free space.");
            ImGui.beginDisabled(!nearby);
            ImGui.beginDisabled(all.get());
            ImGui.setNextItemWidth(150);
            if (ImGui.inputInt("Amount", amount)) amount.set(Math.max(1, amount.get()));
            ImGui.endDisabled();
            ImGui.sameLine();
            ImGui.checkbox("All that fits", all);
            ImGui.sameLine();
            if (ImGui.button("Deposit all")) depositAll(entity, structure);
            ImGui.sameLine();
            if (ImGui.button("Take all")) takeAll(entity, structure);
            ImGui.endDisabled();
        }
        ImGui.textWrapped("Carried resources are lost on reload. Deposit them before saving.");
        stockTable(entity, structure, nearby, space);
        ImGui.end();
        return close;
    }

    public void renderHover(Entity entity, float left, float top, float width, float height) {
        var structure = StructureComponent.mapper.get(entity);
        long space = structure.structControl.freeInventorySpace();
        ImGui.setNextWindowPos(left, top);
        ImGui.setNextWindowSize(width, height);
        ImGui.begin("##quickTransfer", ImGuiWindowFlags.NoTitleBar | ImGuiWindowFlags.NoResize
                | ImGuiWindowFlags.NoMove | ImGuiWindowFlags.NoSavedSettings
                | ImGuiWindowFlags.NoFocusOnAppearing | ImGuiWindowFlags.NoNav);
        ImGui.textUnformatted(StructureIcons.name(structure.structControl) + "   (" + x + ", " + y + ")");
        ImGui.textDisabled(space + " free");
        ImGui.sameLine();
        if (ImGui.radioButton("1", !all.get() && amount.get() == 1)) {
            all.set(false);
            amount.set(1);
        }
        ImGui.sameLine();
        if (ImGui.radioButton("10", !all.get() && amount.get() == 10)) {
            all.set(false);
            amount.set(10);
        }
        ImGui.sameLine();
        if (ImGui.radioButton("All that fits", all.get())) all.set(true);
        stockTable(entity, structure, true, space);
        ImGui.end();
    }

    private void stockTable(Entity entity, StructureComponent structure, boolean nearby, long space) {
        if (error != null) ImGui.textColored(255, 145, 90, 255, error);

        boolean empty = true;
        if (ImGui.beginTable("Stock", structure == null ? 2 : 4, ImGuiTableFlags.RowBg | ImGuiTableFlags.ScrollY)) {
            ImGui.tableSetupColumn("Resource");
            ImGui.tableSetupColumn("Carried", ImGuiTableColumnFlags.WidthFixed, 88);
            if (structure != null) {
                ImGui.tableSetupColumn("Structure", ImGuiTableColumnFlags.WidthFixed, 88);
                ImGui.tableSetupColumn("Transfer", ImGuiTableColumnFlags.WidthFixed, 136);
            }
            ImGui.tableSetupScrollFreeze(0, 1);
            ImGui.tableHeadersRow();
            for (var type : ResourceType.values()) {
                long carried = player.carried(type);
                long stored = structure == null ? 0 : structure.resources.getOrDefault(type, 0L);
                if (carried == 0 && stored == 0) continue;
                empty = false;
                ImGui.tableNextColumn();
                ImGui.textWrapped(ProductionTreeTable.label(type));
                ImGui.tableNextColumn();
                ImGui.textUnformatted(Long.toString(carried));
                if (structure == null) continue;
                ImGui.tableNextColumn();
                ImGui.textUnformatted(Long.toString(stored));
                ImGui.tableNextColumn();
                ImGui.pushID(type.ordinal());
                ImGui.beginDisabled(!nearby);
                transfer(entity, type, stored, true);
                ImGui.sameLine();
                transfer(entity, type, Math.min(space, carried), false);
                ImGui.endDisabled();
                ImGui.popID();
            }
            if (empty) {
                ImGui.tableNextColumn();
                ImGui.textDisabled(structure == null ? "Inventory empty" : "Both inventories empty");
            }
            ImGui.endTable();
        }
    }

    private void depositAll(Entity entity, StructureComponent structure) {
        try {
            long remaining = structure.structControl.freeInventorySpace();
            for (var type : ResourceType.VALUES) {
                if (remaining <= 0) break;
                long carried = player.carried(type);
                long amountToPut = Math.min(carried, remaining);
                if (amountToPut > 0) {
                    player.putResourcesTo(entity, type, amountToPut);
                    remaining -= amountToPut;
                }
            }
            error = null;
        } catch (GameException e) {
            error = e.getMessage();
        }
    }

    private void takeAll(Entity entity, StructureComponent structure) {
        try {
            for (var type : ResourceType.VALUES) {
                long stored = structure.resources.getOrDefault(type, 0L);
                if (stored > 0) player.takeResourcesFrom(entity, type, stored);
            }
            error = null;
        } catch (GameException e) {
            error = e.getMessage();
        }
    }

    private void transfer(Entity entity, ResourceType type, long limit, boolean take) {
        long quantity = all.get() ? limit : amount.get();
        ImGui.beginDisabled(quantity <= 0 || quantity > limit);
        if (ImGui.button(take ? "Take" : "Put", 62, 0)) {
            try {
                if (take) player.takeResourcesFrom(entity, type, quantity);
                else player.putResourcesTo(entity, type, quantity);
                error = null;
            } catch (GameException e) {
                error = e.getMessage();
            }
        }
        ImGui.endDisabled();
    }
}
