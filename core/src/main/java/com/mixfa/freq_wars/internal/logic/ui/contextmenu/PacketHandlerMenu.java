package com.mixfa.freq_wars.internal.logic.ui.contextmenu;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.mixfa.freq_wars.api.model.GameException;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.ui.SystemsContainer;
import imgui.ImGui;

public class PacketHandlerMenu implements RenderableMenu {
    private final SystemsContainer sc;
    private final StructureComponent structCmp;


    public PacketHandlerMenu(int x, int y, SystemsContainer sc) {
        var entity = sc.mapSystem().findEntity(x, y);
        if (entity == null) throw new GameException("Entity not found");
        structCmp = StructureComponent.mapper.get(entity);
        this.sc = sc;
    }


    @Override
    public boolean render() {
        if (structCmp == null) return true;
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE))
            return true;

        ImGui.begin("Packet Handler Menu");
        ImGui.text("Packet handlers:");
        for (var entry : structCmp.structControl.onTokenReceived.entrySet()) {
            var handler = entry.getKey();
            var isEnabled = entry.getValue();
            if (ImGui.checkbox(entry.getKey().getClass().descriptorString(), isEnabled)) {
                structCmp.structControl.onTokenReceived.put(handler, !isEnabled);
            }
        }

        ImGui.end();

        return false;
    }
}