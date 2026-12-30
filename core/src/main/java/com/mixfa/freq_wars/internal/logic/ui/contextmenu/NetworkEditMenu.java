package com.mixfa.freq_wars.internal.logic.ui.contextmenu;

import com.mixfa.freq_wars.internal.logic.ui.UiUtils;
import com.mixfa.freq_wars.internal.logic.ui.EscapeKeyInput;

import com.badlogic.gdx.Gdx;
import com.mixfa.freq_wars.internal.logic.ui.StructureIcons;
import com.badlogic.gdx.Input;
import com.carrotsearch.hppc.ObjectLongHashMap;
import com.mixfa.freq_wars.api.core.GameCtx;
import com.mixfa.freq_wars.api.core.GameConstants;
import com.mixfa.freq_wars.api.enumeration.NotificationType;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.nsdata.NetworkStructData;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.structure.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.mining.component.MinerComponent;
import com.mixfa.freq_wars.internal.logic.resource.component.ResourceProcessorComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.ui.NetworkEditManipulationMenu;
import com.mixfa.freq_wars.internal.logic.ui.SystemsContainer;
import com.mixfa.freq_wars.internal.utils.PinIdGenerator;
import com.mixfa.freq_wars.internal.utils.Utils;
import imgui.ImGui;
import imgui.extension.nodeditor.NodeEditor;
import imgui.extension.nodeditor.NodeEditorContext;
import imgui.extension.nodeditor.flag.NodeEditorPinKind;
import imgui.flag.ImGuiTableFlags;
import imgui.flag.ImGuiWindowFlags;
import imgui.type.ImBoolean;
import imgui.type.ImLong;
import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@RequiredArgsConstructor
public class NetworkEditMenu implements RenderableMenu {
    private final SystemsContainer sc;

    private static final float GRID_SCALE_X = 115.0f;
    private static final float GRID_SCALE_Y = 115.0f;

    private final NodeEditorContext nodeContext = NodeEditor.createEditor();
    private boolean destroyed = false;
    private boolean firstFrame = true;

    private boolean renderPins = true;
    private static final int NODE_FLAG_POSITIONED = (1 << 0);

    private final ObjectLongHashMap<ResourceType> miningTable = new ObjectLongHashMap<>();
    private final List<StructureControlImpl> portsTempArray = new ArrayList<>();

    private final Comparator<StructureControlImpl> nodePosYComparator = (ctrl1, ctrl2) -> Float.compare(
            NodeEditor.getNodePositionY(ctrl1.id()),
            NodeEditor.getNodePositionY(ctrl2.id())
    );

    private final NetworkEditManipulationMenu.ConfigureButton configureButton = new NetworkEditManipulationMenu.ConfigureButton();
    private final ImBoolean windowOpen = new ImBoolean(true);
    private NetworkEditManipulationMenu currentNetworkEditManipulationMenu;

    public static StructureControlImpl getNodeByEmptyPid(Iterable<StructureControlImpl> nodes, long emtyPinId) {
        var nodeId = PinIdGenerator.extractNodeIdFromEmptyPin(emtyPinId);
        return getNodeById(nodes, nodeId);
    }

    public static StructureControlImpl getNodeById(Iterable<StructureControlImpl> nodes, long id) {
        for (StructureControlImpl node : nodes)
            if (node.id() == id)
                return node;

        return null;
    }

    private static String getNodeType(StructureControlImpl node) {
        return ProductionTreeTable.label(StructureComponent.mapper.get(node.entity()).type);
    }

    public static int getNodeColor(StructureControlImpl node) {
        var type = StructureComponent.mapper.get(node.entity()).type;
        return switch (type) {
            case CLOUD_STORAGE -> 0xFF00FF00;
            case RADAR -> 0xFF57a839;
            case JAMMER -> -14739543;
            case MINER -> -14700887;
            case HEALER -> 0xFF44f005;
            case DATABASE -> -2117463;
            case PROCESSOR -> -1030747;
            case TRANSMITTER -> -983131;
            default -> -3145775;
        };
    }

    @Override
    public void close() {
        if (!destroyed) {
            destroyed = true;
            NodeEditor.destroyEditor(nodeContext);
        }
    }

    @Override
    public boolean render() {
        if (currentNetworkEditManipulationMenu == null && EscapeKeyInput.consumePress())
            return true;

        boolean closed = false;
        windowOpen.set(true);
        ImGui.begin("Network Edit Menu", windowOpen);
        if (ImGui.button("Close [Esc]")) closed = true;
        ImGui.sameLine();
        if (ImGui.checkbox("Show ports for nodes", renderPins))
            renderPins ^= true;

        NodeEditor.setCurrentEditor(nodeContext);
        NodeEditor.begin("NetworkEditor");

        var networkModel = sc.networkModel();
        var nodes = networkModel.getNodes();

        // 1. Отрисовка нод
        for (var node : nodes) {
            var nodeId = node.id();


            if (!Flags.hasFlag(node.flags(), NODE_FLAG_POSITIONED)) {
                float nodeX = node.x() * GRID_SCALE_X;
                float nodeY = -node.y() * GRID_SCALE_Y;
                nodeX -= (GameConstants.WORLD_WIDTH / 2f) * GRID_SCALE_X;
                nodeY -= (GameConstants.WORLD_HEIGHT / 2f) * GRID_SCALE_Y;
                node.flags(Flags.setFlag(node.flags(), NODE_FLAG_POSITIONED));
                NodeEditor.setNodePosition(nodeId, nodeX, nodeY);
            }

            var nodeX = NodeEditor.getNodePositionX(nodeId);
            var nodeY = NodeEditor.getNodePositionY(nodeId);

            NodeEditor.beginNode(nodeId);
            var nodeColor = getNodeColor(node);
            ImGui.textColored(nodeColor, StructureIcons.name(node));
            ImGui.textColored(nodeColor, getNodeType(node));
            ImGui.spacing();

            var resourceProcessorComponent = ResourceProcessorComponent.mapper.get(node.entity);
            if (resourceProcessorComponent != null) {
                ImGui.dummy(240.0f, 0.0f);

                int tableFlags = ImGuiTableFlags.Borders | ImGuiTableFlags.RowBg | ImGuiTableFlags.SizingFixedFit;
                UiUtils.renderImGuiResourceTableAndPerSecond("Conversion inputs", resourceProcessorComponent.conversionInputs.entrySet(), resourceProcessorComponent.timer.tickDuration(), tableFlags);
                UiUtils.renderImGuiResourceTableAndPerSecond("Conversion outputs", resourceProcessorComponent.conversionOutputs.entrySet(), resourceProcessorComponent.timer.tickDuration(), tableFlags);
            }

            var workloadData = node.findFirstDataOfClass(NetworkStructData.WorkloadData.class);
            if (workloadData != null) {
                ImGui.text("Load: ");
                ImGui.sameLine();
                ImGui.text(String.valueOf(workloadData.load()));
            }

            var minerComp = MinerComponent.mapper.get(node.entity);
            if (minerComp != null) {

                miningTable.clear();
                minerComp.production(sc.mapSystem().getEngine(), node.entity, miningTable);

                UiUtils.renderImGuiResourceTableAndPerSecond(
                        "Mining:", miningTable, minerComp.timer.tickDuration(), 0
                );

            }

            var settings = configureButton.render(sc, node.entity, Utils.makeImGuiId("Configure node", nodeId),
                    currentNetworkEditManipulationMenu == null, currentNetworkEditManipulationMenu);
            if (settings != null) currentNetworkEditManipulationMenu = settings;

            ImGui.spacing();

            if (renderPins) {
                portsTempArray.clear();
                for (var port : node.ports().inputs())
                    portsTempArray.add(port);
                portsTempArray.sort(nodePosYComparator);

                for (StructureControlImpl source : portsTempArray) {
                    var attrId = PinIdGenerator.makeInputAttributeId(node.id(), source.id());
                    NodeEditor.beginPin(attrId, NodeEditorPinKind.Input);
                    ImGui.bullet();
                    NodeEditor.endPin();
                    ImGui.sameLine();
                    ImGui.text("<- ");
                    ImGui.sameLine();
                    ImGui.textColored(getNodeColor(source), StructureIcons.name(source));
                }

                portsTempArray.clear();
                for (var port : node.ports().outputs())
                    portsTempArray.add(port);
                portsTempArray.sort(nodePosYComparator);

                for (StructureControlImpl target : portsTempArray) {
                    var attrId = PinIdGenerator.makeOutputAttributeId(node.id(), target.id());
                    ImGui.textColored(getNodeColor(target), StructureIcons.name(target));
                    ImGui.sameLine();
                    ImGui.text(" ->");
                    ImGui.sameLine();
                    NodeEditor.beginPin(attrId, NodeEditorPinKind.Output);
                    ImGui.bullet();
                    NodeEditor.endPin();
                }

                NodeEditor.beginPin(PinIdGenerator.makeEmptyPinId(node.id(), 0), NodeEditorPinKind.Input);
                ImGui.bulletText("In");
                NodeEditor.endPin();
                ImGui.sameLine();
                NodeEditor.beginPin(PinIdGenerator.makeEmptyPinId(node.id(), 1), NodeEditorPinKind.Output);
                ImGui.bulletText("Out");
                NodeEditor.endPin();
            }
            NodeEditor.endNode();
        }

        // 2. Отрисовка связей
        for (var node : nodes) {
            for (var target : node.ports().outputs()) {
                var startPinId = PinIdGenerator.makeOutputAttributeId(node.id(), target.id());
                var endPinId = PinIdGenerator.makeInputAttributeId(target.id(), node.id());
                var linkId = PinIdGenerator.makeDirectedLinkId(node.id(), target.id());

                NodeEditor.link(linkId, startPinId, endPinId);
            }
        }

        // 3. Создание связей
        if (NodeEditor.beginCreate()) {
            ImLong startPin = new ImLong();
            ImLong endPin = new ImLong();

            if (NodeEditor.queryNewLink(startPin, endPin)) {
                long sPin = startPin.get();
                long ePin = endPin.get();
                if (sPin != ePin && PinIdGenerator.isEmptyPin(sPin) && PinIdGenerator.isEmptyPin(ePin)) {
                    int sSlot = PinIdGenerator.extractSlotFromEmptyPin(sPin);
                    int eSlot = PinIdGenerator.extractSlotFromEmptyPin(ePin);
                    if (sSlot != eSlot && NodeEditor.acceptNewItem()) {
                        var startNode = networkModel.node(PinIdGenerator.extractNodeIdFromEmptyPin(sPin));
                        var endNode = networkModel.node(PinIdGenerator.extractNodeIdFromEmptyPin(ePin));
                        var from = sSlot == 1 ? startNode : endNode;
                        var to = sSlot == 1 ? endNode : startNode;

                        if (from != null && to != null)
                            try {
                                networkModel.connectOneWay(from, to);
                            } catch (Exception e) {
                                GameCtx.logger().logException(e);
                                sc.notificationDisplay().addForEntity(from.entity(), "Wiring",
                                        StructureIcons.textName(from.entity()) + " -> " + StructureIcons.textName(to.entity()) + "\n" + e.getMessage(),
                                        NotificationType.BAD);
                            }
                    }
                }
            }
        }
        NodeEditor.endCreate();

        // 4. Удаление связей
        if (NodeEditor.beginDelete()) {
            ImLong deletedLinkId = new ImLong();

            if (NodeEditor.queryDeletedLink(deletedLinkId)) {
                long linkId = deletedLinkId.get();
                var fromId = PinIdGenerator.extractFromNodeFromLink(linkId);
                var toId = PinIdGenerator.extractToNodeFromLink(linkId);

                var fromNode = networkModel.node(fromId);
                var toNode = networkModel.node(toId);
                if (fromNode != null && toNode != null) {
                    if (NodeEditor.acceptDeletedItem())
                        try {
                            networkModel.disconnectOneWay(fromNode, toNode);
                        } catch (Exception e) {
                            GameCtx.logger().logException(e);
                            sc.notificationDisplay().addForEntity(fromNode.entity(), "Wiring",
                                    StructureIcons.textName(fromNode.entity()) + " -> " + StructureIcons.textName(toNode.entity()) + "\n" + e.getMessage(),
                                    NotificationType.BAD);
                        }
                }
            }
        }
        NodeEditor.endDelete();

        // Авто-центрирование
        if (firstFrame || Gdx.input.isKeyJustPressed(Input.Keys.C)) {
            firstFrame = false;
            NodeEditor.navigateToContent();
        }

        NodeEditor.suspend();

        if (currentNetworkEditManipulationMenu != null && currentNetworkEditManipulationMenu.render())
            currentNetworkEditManipulationMenu = null;
        // Проверяем ПКМ по Ноде
        final long nodeWithContextMenu = NodeEditor.getNodeWithContextMenu();
        if (nodeWithContextMenu != -1) {
            ImGui.openPopup("node_context");
            ImGui.getStateStorage().setInt(ImGui.getID("selected_node_id"), (int) nodeWithContextMenu);
        }

        // Отрисовка попапа ноды (откроется точно в месте клика ПКМ)
        if (ImGui.isPopupOpen("node_context")) {
            final int targetNodeId = ImGui.getStateStorage().getInt(ImGui.getID("selected_node_id"));
            var targetNode = networkModel.node(targetNodeId);

            if (ImGui.beginPopup("node_context", ImGuiWindowFlags.MenuBar)) {
                if (targetNode != null) {
                    ImGui.text("Node: ");
                    ImGui.sameLine();
                    ImGui.text(StructureIcons.name(targetNode));
                    ImGui.separator();
                    sc.uiServicesContainer().dataEditMenuRenderer().render(targetNode);
                }
                ImGui.endPopup();
            }
        }

        // Проверяем ПКМ по пустому фону холста
        if (NodeEditor.showBackgroundContextMenu()) {
            ImGui.openPopup("background_context");
        }

        if (ImGui.beginPopup("background_context")) {
            if (ImGui.menuItem("Reset View")) {
                NodeEditor.navigateToContent();
                ImGui.closeCurrentPopup();
            }
            ImGui.endPopup();
        }

        NodeEditor.resume();

        NodeEditor.end();
        ImGui.end();

        return closed || !windowOpen.get();
    }
}
