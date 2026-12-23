package com.mixfa.freq_wars.internal.logic.ui.contextmenu;

import com.mixfa.freq_wars.internal.logic.ui.UiUtils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.mixfa.freq_wars.api.core.Game;
import com.mixfa.freq_wars.api.enumeration.StructurePrice;
import imgui.ImGui;
import imgui.flag.ImGuiWindowFlags;

public class UpgradeStructureMenu implements RenderableMenu {

    private enum UpdateType {
        NULL(null),
        MINER(StructurePrice.MINER_UPGRADE),
        PROCESSOR(StructurePrice.PROCESSOR_UPGRADE),
        STRUCTURE(StructurePrice.STRUCTURE_UPDATE);

        public final StructurePrice price;

        UpdateType(StructurePrice price) {
            this.price = price;
        }
    }

    private final UpdateType[] updateTypeValues = UpdateType.values();
    private int selectedTypeId = 0;
    private final int x;
    private final int y;

    private final Game game;

    public UpgradeStructureMenu(Game game, int x, int y) {
        this.game = game;
        this.x = x;
        this.y = y;
    }

    @Override
    public boolean render() {
        selectedTypeId = UiUtils.handleContextMenuKeys(selectedTypeId, updateTypeValues.length);
        if (selectedTypeId == -1)
            return true;

        UiUtils.setNextWindowPosCenter();
        ImGui.begin("Select preferred upgrade type", ImGuiWindowFlags.AlwaysAutoResize | ImGuiWindowFlags.NoDecoration);

        for (int i = 0; i < updateTypeValues.length; i++) {
            var updateType = updateTypeValues[i];
            if (ImGui.selectable(updateType.name(), i == selectedTypeId)) selectedTypeId = i;
        }

        var price = updateTypeValues[selectedTypeId].price;
        ImGui.textUnformatted(ProductionTreeTable.amounts((price == null ? StructurePrice.STRUCTURE_UPDATE : price).getCosts()));
        boolean confirm = ImGui.button("Upgrade") || Gdx.input.isKeyJustPressed(Input.Keys.ENTER);
        ImGui.end();

        if (confirm) {
            game.upgradeStructure(x, y, selectedTypeId >= 0 && selectedTypeId < updateTypeValues.length ? updateTypeValues[selectedTypeId].price : null);
            return true;
        }

        return false;
    }
}