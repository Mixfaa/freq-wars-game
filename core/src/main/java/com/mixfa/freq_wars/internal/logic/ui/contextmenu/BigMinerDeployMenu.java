package com.mixfa.freq_wars.internal.logic.ui.contextmenu;

import com.mixfa.freq_wars.internal.logic.ui.UiUtils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.math.Vector3;
import com.mixfa.freq_wars.api.core.GameConstants;
import com.mixfa.freq_wars.api.enumeration.MinerLevel;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.internal.logic.core.StructureDefinition;
import com.mixfa.freq_wars.internal.logic.core.StructureImplOptions.Option;
import com.mixfa.freq_wars.internal.logic.map.WorldMapTile;
import com.mixfa.freq_wars.internal.logic.mining.component.MinerComponent;
import com.mixfa.freq_wars.internal.logic.structure.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.ui.SystemsContainer;
import imgui.ImGui;
import imgui.flag.ImGuiWindowFlags;

import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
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

                int side = sideOptions[option];
                int deposits = 0;
                boolean free = true;
                float efficiency = MinerComponent.areaEfficiency(side);
                var previewPerCycle = new EnumMap<ResourceType, Double>(ResourceType.class);
                for (int i = x; i < x + side; i++)
                    for (int j = y; j < y + side; j++) {
                        if (!sc.mapSystem().canDeployOnTile(i, j)) free = false;
                        else if (sc.mapSystem().getWorldMap()[i][j] instanceof WorldMapTile.OreDeposit ore) {
                            deposits++;
                            previewPerCycle.merge(
                                ore.oreType,
                                (double) MinerLevel.LEVEL_1.extractionRate * ore.amountSpeedMultiplier * efficiency,
                                Double::sum
                            );
                        }
                    }
                var price = StructureDefinition.bigMinerPrice(side);
                var storage = sc.mapSystem().getEngine().getSystem(CloudStorageSystem.class);
                boolean affordable = storage == null || storage.hasEnoughResources(price);
                ImGui.separator();
                ImGui.textUnformatted(free
                    ? "Ore tiles: " + deposits + "   (" + Math.round(efficiency * 100) + "% per tile)"
                    : "Footprint blocked");
                if (free && !previewPerCycle.isEmpty()) {
                    for (var entry : previewPerCycle.entrySet()) {
                        long per2Sec = Math.max(1L, Math.round(entry.getValue()));
                        ImGui.textColored(120, 235, 165, 255,
                            String.format(Locale.ROOT, "Output: %s  %.1f/s", ProductionTreeTable.label(entry.getKey()), per2Sec / 2.0));
                    }
                }
                ImGui.textUnformatted("Cost: " + ProductionTreeTable.amounts(price.getCosts())
                    + "   |   " + StructureDefinition.minerPowerKw(side) + " kW");
                if (!affordable) ImGui.textColored(255, 145, 90, 255, "Insufficient core stock");

                int col = !free || !affordable ? 0xff5050ff : deposits == 0 ? 0xff42bdff : 0xff99ee60;
                ImGui.getBackgroundDrawList().addRect(minX, minY, maxX, maxY, col, 0.0f, 0, 3.0f);


                if (confirm && free && affordable) {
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
