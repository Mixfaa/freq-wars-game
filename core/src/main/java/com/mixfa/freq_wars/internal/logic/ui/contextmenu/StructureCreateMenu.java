package com.mixfa.freq_wars.internal.logic.ui.contextmenu;

import com.mixfa.freq_wars.internal.logic.ui.UiUtils;
import com.mixfa.freq_wars.internal.logic.ui.EscapeKeyInput;

import com.badlogic.gdx.Gdx;
import com.mixfa.freq_wars.internal.logic.core.StructureDefinition;
import com.badlogic.gdx.Input;
import com.mixfa.freq_wars.api.enumeration.StructureType;
import com.mixfa.freq_wars.internal.logic.core.StructureImplOptions.Option;
import com.mixfa.freq_wars.internal.logic.ui.SystemsContainer;
import com.mixfa.freq_wars.internal.logic.resouceConsuming.component.ResourceConsumerComponent;
import imgui.ImGui;
import imgui.flag.ImGuiWindowFlags;

import java.util.List;

public class StructureCreateMenu implements RenderableMenu {
    private final SystemsContainer sc;
    private final int x;
    private final int y;
    private final StructureType type;
    private final List<Option<Runnable>> availableImpls;
    private int implIndex = 0;

    public StructureCreateMenu(SystemsContainer sc, int x, int y, StructureType type) {
        this.sc = sc;
        this.x = x;
        this.y = y;
        this.type = type;

        this.availableImpls = sc.structureImplOptions().buildOptions(type, sc.game(), x, y);
    }

    @Override
    public boolean render() {
        if (availableImpls.isEmpty())
            return true;
        boolean close = false;

        implIndex = UiUtils.handleContextMenuKeys(implIndex, availableImpls.size());
        if (implIndex == -1)
            return true;

        UiUtils.setNextWindowPosCenter();
        ImGui.begin("Structure creator menu", ImGuiWindowFlags.AlwaysAutoResize | ImGuiWindowFlags.NoDecoration);

        var definition = StructureDefinition.of(type);
        ImGui.separatorText(definition.icon + " " + definition.label + "  /  " + x + ", " + y);
        var supplies = ResourceConsumerComponent.operatingInputs.get(definition.structure);
        if (supplies != null) {
            ImGui.text("Operating supplies every 2 seconds");
            ImGui.text(ProductionTreeTable.amounts(supplies));
        }
        if (definition == StructureDefinition.CPU)
            ImGui.text("Choose a recipe after construction to set inputs.");
        ImGui.separatorText("Behavior");
        int i = 0;
        for (var availableImpl : availableImpls) {
            if (ImGui.selectable(availableImpl.text(), implIndex == i)) {
                implIndex = i;
                close = true;
            }
            ++i;
        }
        if (close || Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            close = true;
            try {
                availableImpls.get(implIndex).action().run();
            } catch (Exception e) {
                sc.errorDisplay().displayError(e, definition.label, x, y);
                e.printStackTrace();
            }
        }
        ImGui.end();

        return close || EscapeKeyInput.consumePress();
    }
}
