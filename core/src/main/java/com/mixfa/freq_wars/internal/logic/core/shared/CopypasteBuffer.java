package com.mixfa.freq_wars.internal.logic.core.shared;

import com.mixfa.freq_wars.api.enumeration.NotificationType;
import com.mixfa.freq_wars.api.nsdata.Copyable;
import com.mixfa.freq_wars.internal.logic.ui.NotificationDisplay;
import imgui.ImGui;
import imgui.flag.ImGuiTableFlags;

import java.util.HashMap;
import java.util.Map;

import static com.mixfa.freq_wars.api.enumeration.NotificationType.INFO;

public final class CopypasteBuffer {
    public static final Map<String, Copyable<?>> storage = new HashMap<>();

    private CopypasteBuffer() {
    }

    public static void renderCopy(Copyable<?> object) {
        ImGui.pushID(object.hashCode());
        if (ImGui.button("Copy object!")) {
            storage.put(object.toString(), object);
            NotificationDisplay.instance
                    .add("Object copied!", String.format("Object: %s copied to buffer", object), INFO);
        }
        ImGui.popID();
    }

    public static void renderMenu() {
        int tableFlags = ImGuiTableFlags.Borders
                | ImGuiTableFlags.RowBg
                | ImGuiTableFlags.Resizable;
        ImGui.beginTable("CopyPaste table", 3, tableFlags);
        ImGui.tableSetupColumn("Name");
        ImGui.tableSetupColumn("Class");
        ImGui.tableSetupColumn("Delete");
        ImGui.tableHeadersRow();
        var iter = storage.entrySet().iterator();
        while (iter.hasNext()) {
            var entry = iter.next();
            var name = entry.getKey();
            var object = entry.getValue();

            ImGui.tableNextRow();
            ImGui.tableSetColumnIndex(0);
            ImGui.text(name);
            ImGui.tableSetColumnIndex(1);
            ImGui.text(object.getClass().getSimpleName());
            ImGui.tableSetColumnIndex(2);
            ImGui.pushID(name.hashCode() + object.hashCode());
            if (ImGui.button("Delete"))
                iter.remove();
            ImGui.popID();
        }

        ImGui.endTable();
    }

    public static <T> void renderPaste(Copyable<T> dst) {
        ImGui.pushID(dst.hashCode());
        if (ImGui.button("Paste"))
            ImGui.openPopup("Paste object");
        ImGui.popID();
        if (ImGui.beginPopupContextItem("Paste object")) {
            ImGui.separatorText("Select object to copy from");
            for (var entry : storage.entrySet()) {
                var name = entry.getKey();
                var src = (Copyable<T>) entry.getValue();

                if (src.getClass().isInstance(dst))
                    if (ImGui.selectable(name)) {
                        src.copyTo((T) dst);
                        NotificationDisplay.instance.add("Object pasted!", "Object pasted from buffer", NotificationType.INFO);
                    }
            }
            ImGui.endPopup();
        }
    }
}