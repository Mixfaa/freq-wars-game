package com.mixfa.freq_wars.internal.logic.ui;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.core.GameCtx;
import com.mixfa.freq_wars.api.enumeration.*;
import com.mixfa.freq_wars.api.network.PacketHandler;
import com.mixfa.freq_wars.api.network.PacketHandlerWrapper;
import com.mixfa.freq_wars.api.network.StructureControl;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.core.shared.AvgCounter;
import com.mixfa.freq_wars.internal.logic.core.shared.CopypasteBuffer;
import com.mixfa.freq_wars.internal.logic.group.component.NameComponent;
import com.mixfa.freq_wars.internal.logic.mining.component.MinerComponent;
import com.mixfa.freq_wars.internal.logic.resource.component.ResourceProcessorComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.task.component.TaskComponent;
import com.mixfa.freq_wars.internal.utils.Utils;
import imgui.ImGui;
import imgui.extension.implot.ImPlot;
import imgui.type.ImString;

import java.util.function.Function;


public class NetworkEditManipulationMenu {
    private final SystemsContainer sc;
    private final Entity entity;

    private final StructureComponent structureComponent;
    private final NameComponent nameComponent;

    private final MinerComponent minerComponent;
    private final ResourceProcessorComponent resourceProcessorComponent;
    private final TaskComponent taskComponent;

    private static final ProcessingModule[] availableModules = ProcessingModule.values();
    private static final ResourceConvertion[] convertions = ResourceConvertion.values();

    private final AvgCounter backpressureAvgCounter = new AvgCounter();

    private final ImString nameImString = new ImString();

    private static final float[] history = new float[10];

    public NetworkEditManipulationMenu(SystemsContainer sc, Entity entity) {
        this.sc = sc;
        this.entity = entity;

        this.structureComponent = StructureComponent.mapper.get(entity);
        this.nameComponent = NameComponent.mapper.get(entity);
        this.minerComponent = MinerComponent.mapper.get(entity);
        this.resourceProcessorComponent = ResourceProcessorComponent.mapper.get(entity);
        this.taskComponent = TaskComponent.mapper.get(entity);
    }

    private void renderPacketHandlerMenu() {
        var packetHandlers = structureComponent.structControl.packetHandlers();

        if (ImGui.button("Add new"))
            ImGui.openPopup("add new packet handler");

        if (ImGui.beginPopupContextItem("add new packet handler")) {
            ImGui.separatorText("Select packet handler creator");

            var packetHandlerCreators = StructureImplOptions.getPacketHandlerCreators();

            for (var creatorOption : packetHandlerCreators) {
                if (ImGui.selectable(creatorOption.text())) {
                    var creator = (Function<StructureControl, PacketHandler>) creatorOption.creator();

                    var handler = creator.apply(structureComponent.structControl);
                    structureComponent.structControl.addPacketHandler(handler);
                    NotificationDisplay.instance.add("Packet handler added", "Packet handler added: " + handler, NotificationType.INFO);
                }
            }

            ImGui.endPopup();
        }

        var toDelete = -1;
        for (int i = 0; i < packetHandlers.length; i++) {
            var packetHandler = packetHandlers[i];

            var handlerName = packetHandler.packetHandler.toString().intern();
            ImGui.pushID(i);
            ImGui.textLink(handlerName);
            ImGui.popID();

            if (ImGui.isItemActive() && !ImGui.isItemHovered()) {
                int n_next = i + (ImGui.getMouseDragDelta(0).y < 0.0f ? -1 : 1);
                if (n_next >= 0 && n_next < packetHandlers.length) {
                    packetHandlers[i] = packetHandlers[n_next];

                    packetHandlers[i] = packetHandlers[n_next];
                    packetHandlers[n_next] = packetHandler;
                    ImGui.resetMouseDragDelta();
                }
            }
            ImGui.sameLine();
            ImGui.pushID(100 + i);
            if (ImGui.checkbox("Is enabled", packetHandler.enabled))
                packetHandler.enabled ^= true;
            ImGui.popID();

            ImGui.sameLine();
            ImGui.pushID(1000 + i);
            if (ImGui.button("Delete"))
                toDelete = i;
            ImGui.popID();
        }

        if (toDelete != -1) {
            var copy = new PacketHandlerWrapper[packetHandlers.length - 1];

            System.arraycopy(packetHandlers, 0, copy, 0, toDelete);
            int tailLength = packetHandlers.length - toDelete - 1;
            if (tailLength > 0)
                System.arraycopy(packetHandlers, toDelete + 1, copy, toDelete, tailLength);

            structureComponent.structControl.packetHandlers(copy);
        }
    }

    private void renderSharedMenu() {
        nameImString.set(nameComponent.name);
        if (ImGui.inputText("Node Name", nameImString))
            nameComponent.name = nameImString.get();

        ImGui.text("Network structure level: ");
        ImGui.sameLine();
        ImGui.text(structureComponent.level.name());
        ImGui.sameLine();
        ImGui.text(" Throughput: ");
        ImGui.sameLine();
        ImGui.text(String.valueOf(structureComponent.level.throughput));

        ImGui.sameLine();

        if (ImGui.button("Upgrade")) {
            try {
                sc.structureUpdateSystem().upgradeStruct(entity, StructurePrice.STRUCTURE_UPDATE);
            } catch (Exception e) {
                sc.errorDisplay().displayError(e);
            }
        }

        ImGui.text("AVG Backpressure: ");
        ImGui.sameLine();
        ImGui.text(String.valueOf(backpressureAvgCounter.accept(sc.networkModel().backpressure(entity))));

        if (ImGui.treeNode("Inventory")) {
            Utils.renderImGuiResourceTable("Structure resources", structureComponent.resources.entrySet());
            ImGui.treePop();
        }

        NetworkDataEditMenuRenderer.render(structureComponent.structControl);
    }

    private void renderMinerMenu() {
        ImGui.text("Level: ");
        ImGui.sameLine();
        ImGui.text(minerComponent.level.name());
        ImGui.sameLine();
        ImGui.text(" extraction rate: ");
        ImGui.sameLine();
        ImGui.text(String.valueOf(minerComponent.level.extractionRate));

        ImGui.sameLine();
        if (ImGui.button(" Upgrade ")) {
            try {
                sc.structureUpdateSystem().upgradeStruct(entity, StructurePrice.MINER_UPGRADE);
            } catch (Exception e) {
                sc.errorDisplay().displayError(e);
            }
        }
    }

    private void renderProcessorMenu() {
        ImGui.text("Level: ");
        ImGui.sameLine();
        ImGui.text(resourceProcessorComponent.level().name());
        ImGui.sameLine();
        ImGui.text(" multiplier: ");
        ImGui.sameLine();
        ImGui.text(String.valueOf(resourceProcessorComponent.level().ioMultiplier));

        ImGui.sameLine();
        if (ImGui.button(" Upgrade ")) {
            try {
                sc.structureUpdateSystem().upgradeStruct(entity, StructurePrice.PROCESSOR_UPGRADE);
            } catch (Exception e) {
                sc.errorDisplay().displayError(e);
            }
        }

        if (ImGui.treeNode("Install module")) {
            if (ImGui.beginCombo("Module", resourceProcessorComponent.processingModule.name())) {
                for (ProcessingModule availableModule : availableModules)
                    if (ImGui.selectable(availableModule.name(), availableModule == resourceProcessorComponent.processingModule)) {
                        try {
                            sc.resourceProcessingSystem().installModule(entity, availableModule);
                        } catch (Exception ex) {
                            sc.errorDisplay().displayError(ex);
                        }
                    }
                ImGui.endCombo();
            }
            ImGui.treePop();
        }
        if (ImGui.treeNode("Set convertion")) {

            var currentConvertion = resourceProcessorComponent.resourceConvertion();
            var currentConvertionName = currentConvertion == null ? "empty" : currentConvertion.name();
            if (ImGui.beginCombo("Convertion", currentConvertionName)) {
                for (var convertion : convertions) {
                    var requiredModuleInstalled = convertion.requiredModule() == resourceProcessorComponent.processingModule;
                    ImGui.textColored(requiredModuleInstalled ? 0xFF00FF00 : 0xFF0000FF, requiredModuleInstalled ? "[+]" : "[-]");
                    ImGui.sameLine();
                    if (ImGui.selectable(convertion.name(), convertion == resourceProcessorComponent.resourceConvertion())) {
                        try {
                            resourceProcessorComponent.setResourceConversion(convertion);
                        } catch (Exception ex) {
                            sc.errorDisplay().displayError(ex);
                        }
                    }
                }
                ImGui.endCombo();
            }

            if (currentConvertion != null) {
                Utils.renderImGuiResourceTableAndPerSecond("Convertion inputs", resourceProcessorComponent.conversionInputs.entrySet(), resourceProcessorComponent.timer.tickDuration());
                Utils.renderImGuiResourceTableAndPerSecond("Convertion outputs", resourceProcessorComponent.conversionOutputs.entrySet(), resourceProcessorComponent.timer.tickDuration());
            }
            ImGui.treePop();
        }
        if (ImGui.treeNode("Show workload plot")) {

            // Start the plot - Title is required
            if (ImPlot.beginPlot("Example Plot")) {

                // Render a line graph
                // (Legend Name, X-axis data, Y-axis data)


                GameCtx.instance().getWorkloadProvider().historyOf(Flags.extractId(entity.flags), history);
                ImPlot.plotLine("workload", history);

                // End the plot context
                ImPlot.endPlot();
            }
            ImGui.treePop();
        }
    }

    private static String tabItemNameByType(StructureType type) {
        return type.name();
    }

    private void renderTaskMenu() {
        ImGui.separatorText("Task:");
        Utils.renderImGuiResourceTable("Task target", taskComponent.task.entrySet());
        Utils.renderImGuiResourceTable("Task progress", taskComponent.progress.entrySet());
    }

    private void renderCopyPasteBuffer() {
        CopypasteBuffer.renderMenu();
    }

    public void render() {
        if (ImGui.beginPopupModal("Manipulate node")) {

            if (ImGui.beginTabBar("Menus")) {
                if (ImGui.beginTabItem("Shared")) {
                    renderSharedMenu();
                    ImGui.endTabItem();
                }

                if (ImGui.beginTabItem("Packet handlers")) {
                    renderPacketHandlerMenu();
                    ImGui.endTabItem();
                }

                if (ImGui.beginTabItem(tabItemNameByType(structureComponent.type))) {
                    switch (structureComponent.type) {
                        case MINER -> renderMinerMenu();
                        case PROCESSOR -> renderProcessorMenu();
                        case TASK_STORAGE -> renderTaskMenu();
                    }

                    ImGui.endTabItem();
                }

                if (ImGui.beginTabItem("CopyPaste buffer")) {
                    renderCopyPasteBuffer();
                    ImGui.endTabItem();
                }

                ImGui.endTabBar();
            }

            ImGui.endPopup();
        }
    }
}