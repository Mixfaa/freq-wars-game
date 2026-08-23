package com.mixfa.freq_wars.internal.logic.ui.contextmenu;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.mixfa.freq_wars.api.model.GameException;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.ui.StructureImplOptions;
import com.mixfa.freq_wars.internal.logic.ui.SystemsContainer;
import com.mixfa.freq_wars.internal.utils.Utils;
import imgui.ImGui;
import imgui.type.ImInt;

import java.util.List;
//
//public class PacketHandlerMenu implements RenderableMenu {
//    private final StructureComponent structCmp;
//    private final List<StructureImplOptions.DefaultImplOption> availiableImpls;
//    private final String[] availiableImplsNames;
//    private final ImInt newImplIndex = new ImInt();
//
//    public PacketHandlerMenu(int x, int y, SystemsContainer sc) {
//        var entity = sc.mapSystem().findEntity(x, y);
//        if (entity == null) throw new GameException("Entity not found");
//        structCmp = StructureComponent.mapper.get(entity);
//
//        availiableImpls = StructureImplOptions.getPacketHandlerImpls();
//        availiableImplsNames = availiableImpls.stream().map(StructureImplOptions.DefaultImplOption::text).toArray(String[]::new);
//    }
//
//
//    @Override
//    public boolean render() {
//        if (structCmp == null) return true;
//        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE))
//            return true;
//
//        ImGui.begin("Packet Handler Menu");
//
//        ImGui.combo("Add new handler", newImplIndex, availiableImplsNames);
//        if (ImGui.button("Add handler")) {
//            var index = newImplIndex.get();
//            if (index >= 0 && index < availiableImplsNames.length) {
//                var impl = availiableImpls.get(newImplIndex.get());
//                var creator = ((PacketHandlerCreator) impl.creator());
//                var packetHandler = creator.create(structCmp.structControl);
//                structCmp.structControl.subscribeReceive(packetHandler);
//            }
//        }
//
//        ImGui.text("Packet handlers:");
//        var iter = structCmp.structControl.onTokenReceived().entrySet().iterator();
//        while (iter.hasNext()) {
//            var entry = iter.next();
//
//            var handler = entry.getKey();
//            var isEnabled = entry.getValue();
//            if (ImGui.checkbox(Utils.makeImGuiId(entry.getKey().getClass().descriptorString(), handler.hashCode()), isEnabled)) {
//                structCmp.structControl.onTokenReceived().put(handler, !isEnabled);
//            }
//            ImGui.sameLine();
//            if (ImGui.button(Utils.makeImGuiId("remove", entry.hashCode())))
//                iter.remove();
//        }
//
//
//        ImGui.end();
//
//        return false;
//    }
//}