package com.mixfa.freq_wars.internal.logic.ui.contextmenu;

import com.mixfa.freq_wars.internal.logic.ui.UiUtils;

import com.mixfa.freq_wars.api.enumeration.Technology;
import com.mixfa.freq_wars.api.enumeration.StructurePrice;
import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.mixfa.freq_wars.api.GameException;
import com.mixfa.freq_wars.api.enumeration.ProcessingModule;
import com.mixfa.freq_wars.internal.logic.resource.component.ResourceProcessorComponent;
import com.mixfa.freq_wars.internal.logic.ui.SystemsContainer;
import imgui.ImGui;
import imgui.flag.ImGuiWindowFlags;
import imgui.type.ImBoolean;

public class InstallProcessorModule implements RenderableMenu {
    public static final ProcessingModule[] values = ProcessingModule.values();
    public int selectedOption = 0;
    public final Entity entity;
    public final SystemsContainer sc;
    private final ImBoolean windowOpen = new ImBoolean(true);

    public InstallProcessorModule(int x, int y, SystemsContainer sc) {
        this.sc = sc;
        var ent = sc.mapSystem().findEntity(x, y, ResourceProcessorComponent.mapper::has);
        if (ent == null)
            throw new GameException("Processor not found");

        this.entity = ent;
    }

    @Override
    public boolean render() {
        selectedOption = UiUtils.handleContextMenuKeys(selectedOption, values.length);
        if (selectedOption == -1)
            return true;

        UiUtils.setNextWindowPosCenter();
        windowOpen.set(true);
        ImGui.begin("Install processor module", windowOpen, ImGuiWindowFlags.AlwaysAutoResize);

        for (int i = 0; i < values.length; i++) {
            var value = values[i];

            if (ImGui.selectable(value.name(), selectedOption == i)) selectedOption = i;
        }

        var processor = ResourceProcessorComponent.mapper.get(entity);
        var required = Technology.required(values[selectedOption]);
        boolean unlocked = processor.research.unlocked(required);
        if (!unlocked) ImGui.textUnformatted("Requires research   " + required.title);
        ImGui.textUnformatted(ProductionTreeTable.amounts(StructurePrice.INSTALL_MODULE.getCosts()));
        ImGui.beginDisabled(!unlocked);
        boolean confirm = ImGui.button("Install") || Gdx.input.isKeyJustPressed(Input.Keys.ENTER);
        ImGui.endDisabled();
        confirm &= unlocked;
        ImGui.end();

        if (confirm) {
            if (selectedOption < 0 || selectedOption >= values.length)
                return true;

            var value = values[selectedOption];
            sc.resourceProcessingSystem().installModule(entity, value);
            return true;
        }

        return !windowOpen.get();
    }
}