package com.mixfa.freq_wars.internal.logic.ui.contextmenu;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.mixfa.freq_wars.api.model.GameException;
import com.mixfa.freq_wars.api.model.ResourceType;
import com.mixfa.freq_wars.api.model.nsdata.NetworkStructData;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.ui.SystemsContainer;
import com.mixfa.freq_wars.internal.utils.Utils;
import imgui.ImGui;
import imgui.flag.ImGuiChildFlags;
import imgui.flag.ImGuiWindowFlags;
import imgui.type.ImDouble;
import imgui.type.ImInt;
import imgui.type.ImString;

import java.util.*;
import java.util.function.Consumer;

public class NSDataManager implements RenderableMenu {
    private final StructureComponent structCmp;
    private final ImString newObjectName = new ImString("Placeholder name");
    private Consumer<NetworkStructData> onNewData;
    private boolean showCreateMenu = false;
    private boolean setKeyboardFocus = true;
    private static final NetworkStructData.DataType[] dataOptions = NetworkStructData.DataType.values();
    private NetworkStructData.DataType selectedDataOption = NetworkStructData.DataType.STRING;
    private NetworkStructData selectedData = null;
    private final ImString selectedDataNameField = new ImString();
    private final ImDouble selectedDataNumberField = new ImDouble();
    private final ImString selectedDataStringField = new ImString();
    private final Queue<NetworkStructData> dataToRemove = new ArrayDeque<>();

    public NSDataManager(int x, int y, SystemsContainer sc) {
        var entity = sc.mapSystem().findEntity(x, y);
        if (entity == null) throw new GameException("Entity not found");
        structCmp = StructureComponent.mapper.get(entity);
    }

    private void resetSelected(NetworkStructData data) {
        selectedData = data;
        selectedDataNameField.set(data == null ? "" : data.name());
    }

    private void resetAddDataMenu() {
        selectedDataOption = NetworkStructData.DataType.STRING;
        onNewData = null;
        setKeyboardFocus = true;
        showCreateMenu = false;
        newObjectName.set("Data name");
    }

    private void renderTree(Set<NetworkStructData> dataList) {
        var index = -1;

        for (var data : dataList) {
            ++index;
            ImGui.tableNextRow();
            ImGui.tableNextColumn();

            var renderTreeNode = ImGui.treeNode(Utils.makeImGuiId(data.name(), index));
            if (data instanceof NetworkStructData.ListData listData) {
                ImGui.sameLine();
                if (ImGui.button(Utils.makeImGuiId("Add", index))) {
                    showCreateMenu = true;
                    onNewData = (nsData) -> listData.getValue().add(nsData);
                }
            }
            ImGui.sameLine();
            if (ImGui.button(Utils.makeImGuiId("Remove", index))) {
                dataToRemove.add(data);
                if (data == selectedData)
                    resetSelected(null);
            }

            if (renderTreeNode) {
                if (data instanceof NetworkStructData.ListData listData) {
                    renderTree(listData.getValue());
                } else {
                    resetSelected(data);
                    selectedDataNameField.set(data.name());
                }
                ImGui.treePop();
            }
        }
    }

    @Override
    public boolean render() {
        while (!dataToRemove.isEmpty()) {
            var data = dataToRemove.poll();
            if (!structCmp.structControl.data().remove(data)) {
                for (NetworkStructData entry : structCmp.structControl.data()) {
                    if (!(entry instanceof NetworkStructData.ListData listData))
                        continue;

                    if (listData.getValue().remove(data))
                        break;
                }
            }
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE))
            return true;

        Utils.setNextWindowPosCenter();
        ImGui.begin("Network struct data manager");

        ImGui.beginChild("Network struct data table", 300, 0, ImGuiChildFlags.ResizeX | ImGuiChildFlags.Borders | ImGuiChildFlags.NavFlattened);

        var dataList = structCmp.structControl.data();
        if (dataList.isEmpty())
            ImGui.text("No data objects yet");

        if (ImGui.button("Add") || Gdx.input.isKeyJustPressed(Input.Keys.N)) {
            onNewData = nsData -> structCmp.structControl.data().add(nsData);
            showCreateMenu = true;
        }

        if (ImGui.beginTable("Network struct data", 1)) {
            ImGui.tableSetupColumn("Data objects");
            renderTree(dataList);
            ImGui.endTable();
        }

        ImGui.endChild();
        ImGui.sameLine();
        ImGui.beginChild("Property editor", 300, 0, ImGuiChildFlags.ResizeX | ImGuiChildFlags.Borders | ImGuiChildFlags.NavFlattened);

        if (selectedData != null) {
            if (ImGui.inputText("Property name", selectedDataNameField))
                selectedData.setName(selectedDataNameField.get());

            switch (selectedData) {
                case NetworkStructData.BooleanData booleanData -> {
                    if (ImGui.checkbox("value", booleanData.isValue()))
                        booleanData.setValue(!booleanData.isValue());
                }

                case NetworkStructData.NumberData numberData -> {
                    selectedDataNumberField.set(numberData.getValue().doubleValue());
                    if (ImGui.inputDouble("value", selectedDataNumberField))
                        numberData.setValue(selectedDataNumberField.get());
                }
                case NetworkStructData.StringData stringData -> {
                    selectedDataStringField.set(stringData.getValue());
                    if (ImGui.inputText("value", selectedDataStringField))
                        stringData.setValue(selectedDataStringField.get());
                }
                case NetworkStructData.ResourceData resourcedata -> {
                    ImGui.text("Consuming resources:");

                    for (ResourceType value : ResourceType.VALUES) {
                        if (ImGui.checkbox(value.name(), resourcedata.getResourceTypes().contains(value)))
                        {
                            if (resourcedata.getResourceTypes().contains(value))
                                resourcedata.getResourceTypes().remove(value);
                            else
                                resourcedata.getResourceTypes().add(value);
                        }
                    }
                }
                case NetworkStructData.ConnectionSelectData connectionSelectData -> {
                    var isInverted = connectionSelectData.isInverted();
                    if (ImGui.checkbox("Invert", isInverted))
                        connectionSelectData.setInverted(!isInverted);

                    ImGui.text(Utils.makeEnabledNodesString(isInverted));
                    for (var port : structCmp.structControl.ports()) {
                        var contains = connectionSelectData.getSelectedConnections().contains(port.id());
                        if (ImGui.checkbox(port.name(), contains))
                            if (contains)
                                connectionSelectData.getSelectedConnections().remove(port.id());
                            else
                                connectionSelectData.getSelectedConnections().add(port.id());
                    }
                }
                default -> ImGui.text("Undefined");
            }
        }

        ImGui.endChild();
        ImGui.end();

        if (showCreateMenu) {
            Utils.setNextWindowPosCenter();
            ImGui.begin("Add network struct data", ImGuiWindowFlags.AlwaysAutoResize);
            var option = Utils.handleContextMenuKeys(selectedDataOption.ordinal(), dataOptions.length);
            if (option == -1)
                resetAddDataMenu();

            selectedDataOption = dataOptions[option];

            if (setKeyboardFocus) {
                ImGui.setKeyboardFocusHere();
                setKeyboardFocus = false;
            }
            ImGui.inputText("Data object name", newObjectName);

            if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER) || ImGui.button("Add")) {
                if (onNewData != null)
                    onNewData.accept(selectedDataOption.creator.apply(newObjectName.get(), structCmp.structControl.id()));
                resetAddDataMenu();
            }

            for (NetworkStructData.DataType dataOption : dataOptions) {
                if (ImGui.selectable(dataOption.name(), selectedDataOption == dataOption))
                    selectedDataOption = dataOption;
            }

            ImGui.end();
        }

        return false;
    }
}