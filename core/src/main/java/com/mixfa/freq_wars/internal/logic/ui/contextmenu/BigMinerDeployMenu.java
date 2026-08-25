package com.mixfa.freq_wars.internal.logic.ui.contextmenu;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.math.Vector3;
import com.mixfa.freq_wars.api.model.GameConstants;
import com.mixfa.freq_wars.api.model.Structure;
import com.mixfa.freq_wars.api.model.StructureCreators;
import com.mixfa.freq_wars.internal.logic.core.StructureFactory;
import com.mixfa.freq_wars.internal.logic.ui.StructureImplOptions;
import com.mixfa.freq_wars.internal.logic.ui.SystemsContainer;
import com.mixfa.freq_wars.internal.utils.Utils;
import imgui.ImGui;
import imgui.flag.ImGuiWindowFlags;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class BigMinerDeployMenu implements RenderableMenu {
    private final int x;
    private final int y;
    private final SystemsContainer sc;

    private final List<StructureImplOptions.DefaultImplOption> availiableImpls;
    private int implIndex = 0;
    private int option = 0;

    private int step = 0;

    public static final int[] sideOptions = new int[]{2, 3};

    public BigMinerDeployMenu(SystemsContainer sc, int x, int y) {
        this.x = x;
        this.y = y;
        this.sc = sc;

        this.availiableImpls = new ArrayList<>(StructureImplOptions.getDefaultImplementations().getOrDefault(StructureImplOptions.Type.MINER, Set.of()));
    }

    private final Vector3 tempWorldMinVector = new Vector3();
    private final Vector3 tempWorldMaxVector = new Vector3();

    @Override
    public boolean render() {
        if (availiableImpls.isEmpty())
            return true;


        switch (step) {
            case 0 -> {
                option = Utils.handleContextMenuKeys(option, sideOptions.length);
                if (option == -1)
                    return true;

                Utils.setNextWindowPosCenter();
                ImGui.begin("Big miner deploy", ImGuiWindowFlags.AlwaysAutoResize | ImGuiWindowFlags.NoDecoration);

                for (int i = 0; i < sideOptions.length; i++) {
                    var sideOption = sideOptions[i];
                    ImGui.selectable(String.valueOf(sideOption), i == option);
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

                int col = 0xFFff001e;
                ImGui.getBackgroundDrawList().addRect(minX, minY, maxX, maxY, col, 0.0f, 0, 3.0f);


                if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
                    ++step;
                }

                ImGui.end();
            }
            case 1 -> {
                implIndex = Utils.handleContextMenuKeys(implIndex, availiableImpls.size());
                if (implIndex == -1)
                    return true;

                Utils.setNextWindowPosCenter();
                ImGui.begin("Big miner creator menu", ImGuiWindowFlags.AlwaysAutoResize | ImGuiWindowFlags.NoDecoration);

                int i = 0;
                for (var availiableImpl : availiableImpls) {
                    ImGui.selectable(availiableImpl.text(), implIndex == i);
                    ++i;
                }

                ImGui.end();

                if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
                    var creator = availiableImpls.get(implIndex).creator();
                    StructureFactory.deployBigMiner(x, y, sideOptions[option], (StructureCreators.SimpleStructure<? extends Structure>) creator);

                    return true;
                }
            }
        }

        return false;
    }
}