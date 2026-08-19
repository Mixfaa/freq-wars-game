package com.mixfa.freq_wars.internal.logic.ui.contextmenu;

import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.mixfa.freq_wars.api.model.GameException;
import com.mixfa.freq_wars.api.model.ProcessingModule;
import com.mixfa.freq_wars.internal.logic.resource.component.ResourceProcessorComponent;
import com.mixfa.freq_wars.internal.logic.ui.SystemsContainer;
import com.mixfa.freq_wars.internal.utils.Utils;
import imgui.ImGui;
import imgui.flag.ImGuiWindowFlags;

public class InstallProcessorModule implements RenderableMenu {
    public static final ProcessingModule[] values = ProcessingModule.values();
    public int selectedOption = 0;
    public final Entity entity;
    public final SystemsContainer sc;

    public InstallProcessorModule(int x, int y, SystemsContainer sc) {
        this.sc = sc;
        var ent = sc.mapSystem().findEntity(x, y, ResourceProcessorComponent.mapper::has);
        if (ent == null)
            throw new GameException("Processor not found");

        this.entity = ent;
    }

    @Override
    public boolean render() {
        selectedOption = Utils.handleContextMenuKeys(selectedOption, values.length);
        if (selectedOption == -1)
            return true;


        Utils.setNextWindowPosCenter();
        ImGui.begin("Install processor module", ImGuiWindowFlags.AlwaysAutoResize);

        for (int i = 0; i < values.length; i++) {
            var value = values[i];

            ImGui.selectable(value.name(), selectedOption == i);
        }

        ImGui.end();

        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            if (selectedOption < 0 || selectedOption >= values.length)
                return true;

            var value = values[selectedOption];
            sc.resourceProcessingSystem().installModule(entity, value);
            return true;
        }

        return false;
    }
}