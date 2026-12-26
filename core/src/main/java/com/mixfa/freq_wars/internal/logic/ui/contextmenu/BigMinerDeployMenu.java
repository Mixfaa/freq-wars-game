package com.mixfa.freq_wars.internal.logic.ui.contextmenu;

import com.mixfa.freq_wars.internal.logic.ui.UiUtils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.math.Vector3;
import com.mixfa.freq_wars.api.core.GameConstants;
import com.mixfa.freq_wars.internal.logic.core.StructureImplOptions.Option;
import com.mixfa.freq_wars.internal.logic.structure.component.WorldMapTile;
import com.mixfa.freq_wars.internal.logic.ui.SystemsContainer;
import imgui.ImGui;
import imgui.flag.ImGuiWindowFlags;

import java.util.List;
import java.util.function.IntConsumer;

public class BigMinerDeployMenu implements RenderableMenu {
    private final int x;
    private final int y;
    private final SystemsContainer sc;

    private final List<Option<IntConsumer>> availableImpls;
    private int implIndex = 0;
    private int option = 0;

    private int step = 0;

    public static final int[] sideOptions = new int[]{2, 3};

    public BigMinerDeployMenu(SystemsContainer sc, int x, int y) {
        this.x = x;
        this.y = y;
        this.sc = sc;

        this.availableImpls = sc.structureImplOptions().bigMinerOptions(sc.game(), x, y);
    }

    private final Vector3 tempWorldMinVector = new Vector3();
    private final Vector3 tempWorldMaxVector = new Vector3();

    @Override
    public boolean render() {
        if (availableImpls.isEmpty())
            return true;

        boolean confirm = Gdx.input.isKeyJustPressed(Input.Keys.ENTER);
        switch (step) {
            case 0 -> {
                option = UiUtils.handleContextMenuKeys(option, sideOptions.length);
                if (option == -1)
                    return true;

                UiUtils.setNextWindowPosCenter();
                ImGui.begin("Big miner deploy", ImGuiWindowFlags.AlwaysAutoResize | ImGuiWindowFlags.NoDecoration);

                for (int i = 0; i < sideOptions.length; i++) {
                    var sideOption = sideOptions[i];
                    if (ImGui.selectable(sideOption + " x " + sideOption, i == option)) {
                        option = i;
                        confirm = true;
                    }
                }

                tempWorldMinVector.set(x * GameConstants.TILE_WIDTH, y * GameConstants.TILE_HEIGHT, 0);
                tempWorldMaxVector.set((x + sideOptions[option]) * GameConstants.TILE_WIDTH, ((y + sideOptions[option]) * GameConstants.TILE_HEIGHT), 0);

                sc.camera().project(tempWorldMinVector);
                sc.camera().project(tempWorldMaxVector);

                float screenHeight = Gdx.graphics.getHeight();
                float minX = tempWorldMinVector.x;
                float minY = screenHeight - tempWorldMaxVector.y;
                float maxX = tempWorldMaxVector.x;
                float maxY = screenHeight - tempWorldMinVector.y;

                int deposits = 0;
                boolean free = true;
                for (int i = x; i < x + sideOptions[option]; i++)
                    for (int j = y; j < y + sideOptions[option]; j++) {
                        if (!sc.mapSystem().canDeployOnTile(i, j)) free = false;
                        else if (sc.mapSystem().getWorldMap()[i][j] instanceof WorldMapTile.OreDeposit)
                            deposits++;
                    }
                ImGui.textUnformatted(free ? "Ore tiles   " + deposits : "Footprint blocked");
                int col = !free ? 0xff5050ff : deposits == 0 ? 0xff42bdff : 0xff99ee60;
                ImGui.getBackgroundDrawList().addRect(minX, minY, maxX, maxY, col, 0.0f, 0, 3.0f);


                if (confirm && free) {
                    ++step;
                }

                ImGui.end();
            }
            case 1 -> {
                implIndex = UiUtils.handleContextMenuKeys(implIndex, availableImpls.size());
                if (implIndex == -1)
                    return true;

                UiUtils.setNextWindowPosCenter();
                ImGui.begin("Big miner creator menu", ImGuiWindowFlags.AlwaysAutoResize | ImGuiWindowFlags.NoDecoration);

                int i = 0;
                for (var availableImpl : availableImpls) {
                    if (ImGui.selectable(availableImpl.text(), implIndex == i)) {
                        implIndex = i;
                        confirm = true;
                    }
                    ++i;
                }

                ImGui.end();

                if (confirm) {
                    availableImpls.get(implIndex).action().accept(sideOptions[option]);

                    return true;
                }
            }
        }

        return false;
    }
}
