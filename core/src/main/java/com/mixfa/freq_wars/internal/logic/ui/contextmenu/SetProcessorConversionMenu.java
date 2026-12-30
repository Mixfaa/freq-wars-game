package com.mixfa.freq_wars.internal.logic.ui.contextmenu;

import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.Gdx;
import com.mixfa.freq_wars.api.GameException;
import com.mixfa.freq_wars.internal.logic.resource.component.ResourceProcessorComponent;
import com.mixfa.freq_wars.internal.logic.ui.EscapeKeyInput;
import com.mixfa.freq_wars.internal.logic.ui.SystemsContainer;
import com.mixfa.freq_wars.internal.logic.ui.UiUtils;
import imgui.ImGui;
import imgui.flag.ImGuiCond;
import imgui.flag.ImGuiWindowFlags;
import imgui.type.ImBoolean;

public class SetProcessorConversionMenu implements RenderableMenu {
    private final Entity entity;
    private final ResourceProcessorComponent directProcessor;
    private final ConversionPicker picker;
    private final ImBoolean windowOpen = new ImBoolean(true);

    public SetProcessorConversionMenu(int x, int y, SystemsContainer sc) {
        var ent = sc.mapSystem().findEntity(x, y, ResourceProcessorComponent.mapper::has);
        if (ent == null)
            throw new GameException("Processor not found");

        this.entity = ent;
        this.directProcessor = null;
        this.picker = new ConversionPicker(ResourceProcessorComponent.mapper.get(ent).resourceConversion());
    }

    SetProcessorConversionMenu(ResourceProcessorComponent processor) {
        this.entity = null;
        this.directProcessor = processor;
        this.picker = new ConversionPicker(processor.resourceConversion());
    }

    ConversionPicker picker() {
        return picker;
    }

    private ResourceProcessorComponent processor() {
        return entity != null ? ResourceProcessorComponent.mapper.get(entity) : directProcessor;
    }

    @Override
    public boolean render() {
        float screenWidth = Gdx.graphics != null ? Gdx.graphics.getWidth() : ImGui.getIO().getDisplaySizeX();
        float screenHeight = Gdx.graphics != null ? Gdx.graphics.getHeight() : ImGui.getIO().getDisplaySizeY();
        if (Gdx.graphics != null) {
            UiUtils.setNextWindowPosCenter();
        } else {
            ImGui.setNextWindowPos(screenWidth / 2f, screenHeight / 2f, ImGuiCond.Appearing, 0.5f, 0.5f);
        }
        ImGui.setNextWindowSize(
                Math.min(1040, screenWidth - 24),
                Math.min(640, screenHeight - 24),
                ImGuiCond.Appearing
        );
        return renderWindow() || (Gdx.input != null && EscapeKeyInput.consumePress());
    }

    boolean renderWindow() {
        var processor = processor();
        if (processor == null) return true;

        boolean close = false;
        ConversionPicker.Action action = ConversionPicker.Action.NONE;

        windowOpen.set(true);
        if (ImGui.begin("Set processor conversion", windowOpen, ImGuiWindowFlags.NoCollapse)) {
            if (ImGui.button("Close [Esc]")) close = true;
            ImGui.sameLine();
            var current = processor.resourceConversion();
            String header = ProductionTreeTable.label(processor.processingModule)
                    + "   |   " + ProductionTreeTable.label(processor.level())
                    + " (" + ConversionPicker.formatNumber(processor.level().ioMultiplier) + "x)"
                    + "   |   Active: " + (current == null ? "None" : ProductionTreeTable.label(current));
            ImGui.textUnformatted(header);
            ImGui.separator();

            float tableHeight = Math.max(180f, ImGui.getContentRegionAvailY() - 122f);
            action = picker.render(processor, tableHeight, true, true);
        }
        ImGui.end();

        if (action.clearRecipe()) {
            processor.resourceProcessingUnit.setConversion(null);
            return true;
        }
        if (action.conversion() != null) {
            var recipe = action.conversion();
            if (action.installModuleIfNeeded() && recipe.requiredModule() != processor.processingModule) {
                try {
                    if (processor.installer == null) {
                        processor.resourceProcessingUnit.setConversion(recipe);
                    } else {
                        processor.installer.accept(recipe.requiredModule());
                        processor.resourceProcessingUnit.setConversion(recipe);
                    }
                    return true;
                } catch (GameException e) {
                    picker.setInlineError(e.getMessage() == null ? "Cannot install module" : e.getMessage());
                    return false;
                }
            }
            processor.resourceProcessingUnit.setConversion(recipe);
            return true;
        }

        return close || !windowOpen.get();
    }
}
