package com.mixfa.freq_wars.internal.logic.ui.contextmenu;

import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.mixfa.freq_wars.api.GameException;
import com.mixfa.freq_wars.api.enumeration.ResourceConvertion;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.internal.logic.resource.component.ResourceProcessorComponent;
import com.mixfa.freq_wars.internal.logic.ui.SystemsContainer;
import com.mixfa.freq_wars.internal.utils.Utils;
import imgui.ImGui;
import imgui.flag.ImGuiWindowFlags;

import java.util.Map;

public class SetProcessorConversionMenu implements RenderableMenu {
    private final Entity entity;
    private int selectedConversion = 0;
    private static final ResourceConvertion[] conversions = ResourceConvertion.values();

    public SetProcessorConversionMenu(int x, int y, SystemsContainer sc) {
        var ent = sc.mapSystem().findEntity(x, y, ResourceProcessorComponent.mapper::has);
        if (ent == null)
            throw new GameException("Processor not found");

        this.entity = ent;
    }

    @Override
    public boolean render() {
        selectedConversion = Utils.handleContextMenuKeys(selectedConversion, conversions.length);
        if (selectedConversion == -1)
            return true;

        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            if (selectedConversion >= 0 && selectedConversion < conversions.length)
                ResourceProcessorComponent.mapper.get(entity)
                        .resourceProcessingUnit.setConversion(conversions[selectedConversion]);

            return true;
        }

        Utils.setNextWindowPosCenter();
        ImGui.setNextWindowSize(600, 0);
        ImGui.begin("Set Processor Conversion", ImGuiWindowFlags.NoDecoration);

        var module = ResourceProcessorComponent.mapper.get(entity).processingModule;
        for (int i = 0; i < conversions.length; i++) {
            var supports = conversions[i].requiredModule() == module;
            ImGui.textColored(supports ? 0xFF00FF00 : 0xFF0000FF, supports ? "[+]" : "[-]");
            ImGui.sameLine();
            ImGui.selectable(conversions[i].name(), selectedConversion == i);
        }

        var conversion = conversions[selectedConversion];

        ImGui.columns(2, "Conversion IO", true);

        ImGui.separatorText("Conversion INPUTS");
        ImGui.beginTable("conversion input table", 2);
        ImGui.tableSetupColumn("Resource");
        ImGui.tableSetupColumn("Amount");
        ImGui.tableHeadersRow();

        for (Map.Entry<ResourceType, Long> entry : conversion.input().entrySet()) {

            ImGui.tableNextRow();
            ImGui.tableSetColumnIndex(0);
            ImGui.text(entry.getKey().name());
            ImGui.tableSetColumnIndex(1);
            ImGui.text(String.valueOf(entry.getValue()));

        }

        ImGui.endTable();
        ImGui.nextColumn();

        ImGui.separatorText("Conversion OUTPUTS");
        ImGui.beginTable("conversion output table", 2);
        ImGui.tableSetupColumn("Resource");
        ImGui.tableSetupColumn("Amount");
        ImGui.tableHeadersRow();

        for (Map.Entry<ResourceType, Long> entry : conversion.output().entrySet()) {

            ImGui.tableNextRow();
            ImGui.tableSetColumnIndex(0);
            ImGui.text(entry.getKey().name());
            ImGui.tableSetColumnIndex(1);
            ImGui.text(String.valueOf(entry.getValue()));

        }


        ImGui.endTable();

        ImGui.columns(1);
        ImGui.end();

        return Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE);
    }
}