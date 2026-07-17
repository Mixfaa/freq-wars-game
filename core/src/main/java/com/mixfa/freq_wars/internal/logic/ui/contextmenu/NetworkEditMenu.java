package com.mixfa.freq_wars.internal.logic.ui.contextmenu;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.mixfa.freq_wars.internal.logic.ui.SystemsContainer;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkNode;
import com.mixfa.freq_wars.internal.utils.PinIdGenerator;
import com.mixfa.freq_wars.internal.utils.Utils;
import imgui.ImGui;
import imgui.extension.nodeditor.NodeEditor;
import imgui.extension.nodeditor.NodeEditorContext;
import imgui.extension.nodeditor.flag.NodeEditorPinKind;
import imgui.type.ImLong;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class NetworkEditMenu implements RenderableMenu {
    private final SystemsContainer sc;

    private static final float GRID_SCALE_X = 105.0f;
    private static final float GRID_SCALE_Y = 105.0f;

    private final NodeEditorContext nodeContext = NodeEditor.createEditor();
    private boolean firstFrame = true;

    public static NetworkNode getNodeByEmptyPid(Iterable<NetworkNode> nodes, long emtyPinId) {
        var nodeId = PinIdGenerator.extractNodeIdFromEmptyPin(emtyPinId);
        for (NetworkNode node : nodes) {
            if (node.id() == nodeId)
                return node;
        }
        return null;
    }

    public static NetworkNode getNodeById(Iterable<NetworkNode> nodes, long id) {
        for (NetworkNode node : nodes)
            if (node.id() == id)
                return node;

        return null;
    }

    private static String getNodeType(NetworkNode node) {
        return switch (node) {
            case NetworkNode.RoutingNode _ -> "Routing node";
            case NetworkNode.SourceNode _ -> "Source node";
            case NetworkNode.TerminatingNode _ -> "Terminating node";
        };
    }

    public static int getNodeColor(NetworkNode node) {
        return switch (node) {
            case NetworkNode.RoutingNode _ -> 0xFFFF6BFC;
            case NetworkNode.SourceNode _ -> 0xFF00FF00;
            case NetworkNode.TerminatingNode _ -> 0xFF0000FF;
        };
    }

    @Override
    public boolean render() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE))
            return true;

        ImGui.begin("Network Edit Menu");

        // 1. Инициализация холста
        NodeEditor.setCurrentEditor(nodeContext);
        NodeEditor.begin("NetworkEditor");

        var networkModel = sc.opticFiberSystem().getNetworkModel();
        var nodes = networkModel.getNodes();
 
        for (var node : nodes) {
            var nodeId = node.id();
            float nodeX = node.x() * GRID_SCALE_X;
            float nodeY = -node.y() * GRID_SCALE_Y;
            nodeX -= 64 * GRID_SCALE_X;
            nodeY -= 64 * GRID_SCALE_Y;

            NodeEditor.setNodePosition(nodeId, nodeX, nodeY);
            NodeEditor.beginNode(nodeId);

            // В NodeEditor нет TitleBar, заменяем его обычным текстом и линией
            ImGui.text(node.name());
            ImGui.textColored(getNodeColor(node), getNodeType(node));
            ImGui.spacing();
            ImGui.dummy(0, 4);

            if (node.connections().isEmpty()) {
                NodeEditor.beginPin(PinIdGenerator.makeEmptyPinId(node.id(), 0), NodeEditorPinKind.Input);
                ImGui.text("No connections");
                NodeEditor.endPin();
            } else {
                for (NetworkNode connection : node.connections()) {
                    var attrid = PinIdGenerator.makeAttributeId(node.id(), connection.id());

                    NodeEditor.beginPin(attrid, NodeEditorPinKind.Input);
                    ImGui.text(Utils.makeConnectionName(node, connection));
                    NodeEditor.endPin();
                }

                NodeEditor.beginPin(PinIdGenerator.makeEmptyPinId(node.id(), 0), NodeEditorPinKind.Input);
                ImGui.text("Connect to next node");
                NodeEditor.endPin();
            }

            NodeEditor.endNode();
        }

        for (NetworkNode node : nodes) {
            var nodeId = node.id();

            for (NetworkNode connection : node.connections()) {
                var connectionNodeId = connection.id();

                // Чтобы не рисовать провод дважды (от A к B и от B к A),
                // рисуем его только если ID текущей ноды меньше ID целевой.
                if (nodeId < connectionNodeId) {

                    // Берем ID пина на нашей ноде
                    var startPinId = PinIdGenerator.makeAttributeId(node.id(), connection.id());
                    var endPinId = PinIdGenerator.makeAttributeId(connection.id(), node.id());
                    var linkId = PinIdGenerator.makeLinkId(node.id(), connection.id());

                    // Соединяем ПИН с ПИНОМ
                    NodeEditor.link(linkId, startPinId, endPinId);
                }
            }
        }


        if (NodeEditor.beginCreate()) {
            ImLong startPin = new ImLong();
            ImLong endPin = new ImLong();

            // Если игрок прямо сейчас соединил два пина
            if (NodeEditor.queryNewLink(startPin, endPin)) {
                // Если мы разрешаем это соединение (рисует белый провод)
                if (NodeEditor.acceptNewItem()) {

                    if (startPin.get() != endPin.get()) {
                        var startNode = getNodeByEmptyPid(nodes, startPin.get());
                        var endNode = getNodeByEmptyPid(nodes, endPin.get());

                        if (startNode != null && endNode != null) {
                            startNode.connections().add(endNode);
                            endNode.connections().add(startNode);
                        }
                    }
                }
            }
        }
        NodeEditor.endCreate();

        if (NodeEditor.beginDelete()) {
            ImLong deletedLinkId = new ImLong();

            // Если игрок выделил провод и нажал Delete
            if (NodeEditor.queryDeletedLink(deletedLinkId)) {

                int id = (int) deletedLinkId.get();
                var nodeId = PinIdGenerator.extractFirstNodeFromLink(id);
                var node2Id = PinIdGenerator.extractSecondNodeFromLink(id);

                var node1 = getNodeById(nodes, nodeId);
                var node2 = getNodeById(nodes, node2Id);
                if (node1 != null && node2 != null) {
                    // Если мы разрешаем удаление (например, связь не заблокирована)
                    if (NodeEditor.acceptDeletedItem()) {

                        node1.connections().remove(node2);
                        node2.connections().remove(node1);
                    }
                }
            }
        }
        NodeEditor.endDelete();

        if (firstFrame || Gdx.input.isKeyJustPressed(Input.Keys.C)) {
            firstFrame = false;
            NodeEditor.navigateToContent();
        }

        NodeEditor.end();
        ImGui.end();

        return false;
    }

}
