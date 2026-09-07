package com.mixfa.freq_wars.internal.logic.ui.contextmenu;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.mixfa.freq_wars.api.model.GameCtx;
import com.mixfa.freq_wars.api.model.Structure;
import com.mixfa.freq_wars.api.model.StructureCreators;
import com.mixfa.freq_wars.internal.logic.ui.StructureImplOptions;
import com.mixfa.freq_wars.internal.logic.ui.SystemsContainer;
import com.mixfa.freq_wars.internal.utils.Utils;
import imgui.ImGui;
import imgui.flag.ImGuiWindowFlags;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class StructureCreateMenu implements RenderableMenu {
    private final SystemsContainer sc;
    private final int x;
    private final int y;
    private final StructureImplOptions.Type type;
    private final List<StructureImplOptions.DefaultImplOption> availiableImpls;
    private int implIndex = 0;

    public StructureCreateMenu(SystemsContainer sc, int x, int y, StructureImplOptions.Type type) {
        this.sc = sc;
        this.x = x;
        this.y = y;
        this.type = type;

        this.availiableImpls = new ArrayList<>(StructureImplOptions.getDefaultImplementations().getOrDefault(type, Set.of()));
    }

    @Override
    public boolean render() {
        if (availiableImpls.isEmpty())
            return true;
        boolean close = false;

        implIndex = Utils.handleContextMenuKeys(implIndex, availiableImpls.size());
        if (implIndex == -1)
            return true;

        Utils.setNextWindowPosCenter();
        ImGui.begin("Structure creator menu", ImGuiWindowFlags.AlwaysAutoResize | ImGuiWindowFlags.NoDecoration);

        int i = 0;
        for (var availiableImpl : availiableImpls) {
            ImGui.selectable(availiableImpl.text(), implIndex == i);
            ++i;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            close = true;
            try {
                var creator = availiableImpls.get(implIndex).creator();
                switch (type) {
                    case MINER -> GameCtx.instance().deployMiner(x, y,
                            (StructureCreators.SimpleStructure<? extends Structure>) creator);
                    case PROCESSOR -> GameCtx.instance().deployProcessor(x, y,
                            (StructureCreators.Processor<? extends Structure>) creator);
                    case STRUCTURE -> GameCtx.instance().deployStructure(x, y,
                            (StructureCreators.SimpleStructure<? extends Structure>) creator);
                    case TRANSMITTER ->
                            GameCtx.instance().deployTransmitter(x, y, (StructureCreators.SimpleStructure<? extends Structure>) creator);
                    case JAMMER ->
                            GameCtx.instance().deployJammer(x, y, (StructureCreators.Jammer<? extends Structure>) creator);
                    case HEALER ->
                            GameCtx.instance().deployHealer(x, y, (StructureCreators.SimpleStructure<? extends Structure>) creator);
                    case RADAR ->
                            GameCtx.instance().deployRadar(x, y, (StructureCreators.Radar<? extends Structure>) creator);
                    case PORTABLE_JAMMER ->
                            GameCtx.instance().deployPortableJammer(x, y, (StructureCreators.SimpleStructure<? extends Structure>) creator);
                }
            } catch (Exception e) {
                sc.errorDisplay().displayError(e);
                e.printStackTrace();
            }
        }
        ImGui.end();

        return close || Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE);
    }
}