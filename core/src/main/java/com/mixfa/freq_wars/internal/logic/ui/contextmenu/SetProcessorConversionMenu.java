package com.mixfa.freq_wars.internal.logic.ui.contextmenu;

import com.mixfa.freq_wars.internal.logic.ui.UiUtils;
import com.mixfa.freq_wars.internal.logic.ui.EscapeKeyInput;

import com.mixfa.freq_wars.api.enumeration.Technology;
import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.mixfa.freq_wars.api.GameException;
import com.mixfa.freq_wars.api.enumeration.ResourceConversion;
import com.mixfa.freq_wars.api.core.GameConstants;
import com.mixfa.freq_wars.internal.logic.resource.component.ResourceProcessorComponent;
import com.mixfa.freq_wars.internal.logic.ui.SystemsContainer;
import imgui.ImGui;
import imgui.flag.ImGuiWindowFlags;


public class SetProcessorConversionMenu implements RenderableMenu {
    private final Entity entity;
    private int selectedConversion = 0;
    private static final ResourceConversion[] conversions = ResourceConversion.values();

    public SetProcessorConversionMenu(int x, int y, SystemsContainer sc) {
        var ent = sc.mapSystem().findEntity(x, y, ResourceProcessorComponent.mapper::has);
        if (ent == null)
            throw new GameException("Processor not found");

        this.entity = ent;
        var current = ResourceProcessorComponent.mapper.get(ent).resourceConversion();
        if (current != null) selectedConversion = current.ordinal();
    }

    @Override
    public boolean render() {
        selectedConversion = UiUtils.handleContextMenuKeys(selectedConversion, conversions.length);
        if (selectedConversion == -1)
            return true;

        UiUtils.setNextWindowPosCenter();
        ImGui.setNextWindowSize(600, 0);
        ImGui.begin("Set Processor Conversion", ImGuiWindowFlags.NoDecoration);

        var processor = ResourceProcessorComponent.mapper.get(entity);
        var module = processor.processingModule;
        ImGui.beginChild("Recipes", 0, Math.min(300, Gdx.graphics.getHeight() * .35f));
        for (int i = 0; i < conversions.length; i++) {
            var supports = conversions[i].requiredModule() == module
                    && processor.research.unlocked(Technology.required(conversions[i]));
            ImGui.textColored(supports ? 0xFF00FF00 : 0xFF0000FF, supports ? "[+]" : "[-]");
            ImGui.sameLine();
            if (ImGui.selectable(conversions[i].name(), selectedConversion == i)) selectedConversion = i;
            if (selectedConversion == i && (ImGui.isWindowAppearing()
                    || Gdx.input.isKeyJustPressed(Input.Keys.UP) || Gdx.input.isKeyJustPressed(Input.Keys.DOWN)))
                ImGui.setScrollHereY();
        }

        ImGui.endChild();
        var conversion = conversions[selectedConversion];
        var required = Technology.required(conversion);
        boolean unlocked = processor.research.unlocked(required);
        if (!unlocked) ImGui.textColored(255, 155, 90, 255, "Research " + required.title + " first");
        ImGui.text("Requires " + conversion.requiredModule());
        ImGui.textWrapped(conversion.description());

        ImGui.separatorText("Base cycle  /  " + conversion.tickDuration() / (float) GameConstants.TICKS_PER_SECOND + " s");
        ImGui.textWrapped("Needs   " + ProductionTreeTable.amounts(conversion.input()));
        ImGui.textWrapped("Makes   " + ProductionTreeTable.amounts(conversion.output()));
        ImGui.separator();
        ImGui.beginDisabled(!unlocked);
        boolean confirm = (ImGui.button("Set conversion") || Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) && unlocked;
        ImGui.endDisabled();
        ImGui.end();

        if (confirm) {
            if (selectedConversion >= 0 && selectedConversion < conversions.length)
                ResourceProcessorComponent.mapper.get(entity)
                        .resourceProcessingUnit.setConversion(conversions[selectedConversion]);

            return true;
        }

        return EscapeKeyInput.consumePress();
    }
}
