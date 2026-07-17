package com.mixfa.freq_wars.internal.logic.ui.contextmenu;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.mixfa.freq_wars.api.model.GameCtx;
import com.mixfa.freq_wars.api.model.Structure;
import com.mixfa.freq_wars.api.model.StructureCreators;
import com.mixfa.freq_wars.api.model.control.Router;
import com.mixfa.freq_wars.api.model.impls.DefaultImpl;
import com.mixfa.freq_wars.internal.logic.ui.SystemsContainer;
import com.mixfa.freq_wars.internal.utils.Utils;

import imgui.ImGui;
import imgui.flag.ImGuiWindowFlags;

public class StructreCreateMenu implements RenderableMenu {
    private final SystemsContainer sc;
    private final int x;
    private final int y;
    private final Type type;
    private final List<DefaultImplOption> availiableImpls;
    private int implIndex = 0;

    public StructreCreateMenu(SystemsContainer sc, int x, int y, Type type) {
        this.sc = sc;
        this.x = x;
        this.y = y;
        this.type = type;

        this.availiableImpls = defaultImplementations.getOrDefault(type, List.of());
    }

    public enum Type {
        MINER, PROCESSOR, STRUCTURE, ROUTER, TRANSMITTER
    }

    private record DefaultImplOption(String text, Object creator) {
    }

    private static final Map<Type, List<DefaultImplOption>> defaultImplementations = Map.of(Type.MINER,
            List.of(new DefaultImplOption(
                    "Miner sending to nearest transmitter", DefaultImpl.minerSendingToNearestTransmitter())),
            Type.ROUTER,
            List.of(new DefaultImplOption("To cloud storage router", DefaultImpl.cloudStorageRouter()),
                    new DefaultImplOption("Circut router", DefaultImpl.circuitRouter())),
            Type.TRANSMITTER,
            List.of(new DefaultImplOption("To cloud storage router", DefaultImpl.cloudStorageRouter())));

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
        for (DefaultImplOption availiableImpl : availiableImpls) {
            ImGui.selectable(availiableImpl.text, implIndex == i);
            ++i;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            close = true;
            try {
                var creator = availiableImpls.get(implIndex).creator;
                switch (type) {
                case MINER -> GameCtx.instance().deployMiner(x, y,
                        (StructureCreators.Miner<? extends Structure>) creator);
                case PROCESSOR -> GameCtx.instance().deployProcessor(x, y,
                        (StructureCreators.Processor<? extends Structure>) creator);
                case STRUCTURE -> GameCtx.instance().deployStructure(x, y,
                        (StructureCreators.SimpleStructure<? extends Structure>) creator);
                case ROUTER -> GameCtx.instance().deployRouter(x, y, (Supplier<Router>) creator);
                case TRANSMITTER -> GameCtx.instance().deployTransmitter(x, y, (Supplier<Router>) creator);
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