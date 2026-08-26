package com.mixfa.freq_wars.internal.logic.ui.contextmenu;

import com.mixfa.freq_wars.internal.utils.Utils;
import imgui.ImGui;
import imgui.flag.ImGuiWindowFlags;

public class SaveRecoverMenu implements RenderableMenu {
    private final boolean save;

    public SaveRecoverMenu(boolean save) {
        this.save = save;
    }

    private boolean renderSaveMenu() {

        Utils.setNextWindowPosCenter();
        ImGui.begin("Save game", ImGuiWindowFlags.AlwaysAutoResize);
        try {



        } catch (Exception exception) {
        } finally {
            ImGui.end();
        }

        return false;
    }

    private boolean renderLoadMenu() {
        return false;
    }

    @Override
    public boolean render() {
        return save ? renderSaveMenu() : renderLoadMenu();
    }
}