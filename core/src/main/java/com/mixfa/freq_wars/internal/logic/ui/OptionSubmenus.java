package com.mixfa.freq_wars.internal.logic.ui;

import imgui.ImGui;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

/**
 * Caches and renders ImGui menu options grouped by {@code "Category: Label"} prefixes.
 */
final class OptionSubmenus<T> {
    private record MenuOption<T>(String name, String label, T value) {}
    private record OptionSubmenu<T>(String name, List<MenuOption<T>> options) {}
    private record Parsed<T>(List<MenuOption<T>> directOptions, List<OptionSubmenu<T>> submenus) {
        static <T> Parsed<T> from(Map<String, T> options) {
            var directOptions = new ArrayList<MenuOption<T>>();
            var submenuOptions = new LinkedHashMap<String, List<MenuOption<T>>>();
            for (var option : options.entrySet()) {
                String name = option.getKey();
                int separator = name.indexOf(": ");
                if (separator < 0) {
                    directOptions.add(new MenuOption<>(name, name, option.getValue()));
                    continue;
                }
                String submenu = name.substring(0, separator);
                String label = name.substring(separator + 2);
                submenuOptions.computeIfAbsent(submenu, _ -> new ArrayList<>())
                    .add(new MenuOption<>(name, label, option.getValue()));
            }
            var submenus = new ArrayList<OptionSubmenu<T>>(submenuOptions.size());
            submenuOptions.forEach((name, children) ->
                submenus.add(new OptionSubmenu<>(name, List.copyOf(children))));
            return new Parsed<>(List.copyOf(directOptions), List.copyOf(submenus));
        }
    }

    private Map<String, T> sourceSnapshot = Map.of();
    private Parsed<T> parsed = new Parsed<>(List.of(), List.of());
    private boolean initialized;

    void render(Map<String, T> options, BiConsumer<String, T> onSelected) {
        if (!initialized || !sourceSnapshot.equals(options)) {
            sourceSnapshot = new LinkedHashMap<>(options);
            parsed = Parsed.from(sourceSnapshot);
            initialized = true;
        }
        for (var option : parsed.directOptions()) {
            if (ImGui.selectable(option.label())) onSelected.accept(option.name(), option.value());
        }
        for (var submenu : parsed.submenus()) {
            if (ImGui.beginMenu(submenu.name())) {
                for (var option : submenu.options()) {
                    if (ImGui.selectable(option.label())) onSelected.accept(option.name(), option.value());
                }
                ImGui.endMenu();
            }
        }
    }
}
