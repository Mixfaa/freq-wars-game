package com.mixfa.freq_wars.internal.logic.core.shared;

import imgui.ImGui;

import java.util.HashMap;
import java.util.Map;

public final class CopypasteBuffer {
    public static final Map<String, Object> storage = new HashMap<>();

    private CopypasteBuffer() {
    }


    public static void renderImGui(Object object) {
        if (ImGui.button("Copy object!")) {
            storage.put(object.toString(), object);
        }
    }
}