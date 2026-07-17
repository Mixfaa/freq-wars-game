package com.mixfa.freq_wars.internal.logic.ui.contextmenu;

import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.mixfa.freq_wars.api.model.GameException;
import com.mixfa.freq_wars.api.model.ResourceType;
import com.mixfa.freq_wars.internal.logic.ui.SystemsContainer;
import com.mixfa.freq_wars.internal.utils.Utils;
import imgui.ImGui;
import imgui.flag.ImGuiWindowFlags;

public class InstantTransferMenu implements RenderableMenu {
    private final SystemsContainer sc;
    private final Entity entity;

    public InstantTransferMenu(SystemsContainer sc, int sourceTileX, int sourceTileY) {
        this.sc = sc;
        this.sourceX = sourceTileX;
        this.sourceY = sourceTileY;
        this.entity = sc.mapSystem().findEntity(sourceTileX, sourceTileY);
        if (entity == null)
            throw new GameException("Unable to find entities for tile " + sourceTileX + "x" + sourceTileY);

    }

    private record Direction(
            String text,
            int x,
            int y
    ) {
    }

    private final int sourceX;
    private final int sourceY;
    private int selectedDir = 0;
    private int selectedType = 0;
    private boolean dirSelected = false;
    private static final ResourceType[] resourceTypes = ResourceType.values();

    private static final Direction[] DIRECTIONS = new Direction[]{
            new Direction("Up", 0, 1),
            new Direction("Down", 0, -1),
            new Direction("Left", -1, 0),
            new Direction("Right", 1, 0),
    };


    @Override
    public boolean render() {
        if (!dirSelected) {
            selectedDir = Utils.handleContextMenuKeys(selectedDir, DIRECTIONS.length);
            if (selectedDir == -1)
                return true;
            if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
                dirSelected = true;
            }
            Utils.setNextWindowPosCenter();
            ImGui.begin("select direction", ImGuiWindowFlags.AlwaysAutoResize | ImGuiWindowFlags.NoDecoration);

            for (int i = 0; i < DIRECTIONS.length; i++) {
                var dir = DIRECTIONS[i];
                ImGui.selectable(dir.text, selectedDir == i);
            }

            ImGui.end();
        } else {
            selectedType = Utils.handleContextMenuKeys(selectedType, resourceTypes.length);
            if (selectedType == -1)
                return true;
            if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
                var type = resourceTypes[selectedType];
                var dir = DIRECTIONS[selectedDir];

                var targetEnt = sc.mapSystem().findEntity(
                        sourceX + dir.x,
                        sourceY + dir.y
                );

                sc.inventorySystem().addInstantTransfer(type, entity, targetEnt);
            }
            Utils.setNextWindowPosCenter();
            ImGui.begin("select token type", ImGuiWindowFlags.AlwaysAutoResize | ImGuiWindowFlags.NoDecoration);

            for (int i = 0; i < resourceTypes.length; i++) {
                var type = resourceTypes[i];
                ImGui.selectable(type.name(), selectedType == i);
            }

            ImGui.end();
        }
        return false;
    }
}