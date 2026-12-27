package com.mixfa.freq_wars.internal.logic.ui;

import imgui.ImGui;
import imgui.ImGuiStyle;

import static imgui.flag.ImGuiCol.*;

public final class CyberTheme {
    private CyberTheme() {}

    public static void apply() {
        var style = ImGui.getStyle();
        style.setFramePadding(6, 4);
        style.setFrameRounding(2);
        style.setGrabRounding(1);
        style.setScrollbarRounding(1);
        style.setTabRounding(0);
        style.setWindowRounding(0);
        style.setPopupRounding(0);
        style.setFrameBorderSize(1);
        style.setWindowBorderSize(1);
        style.setPopupBorderSize(1);
        style.setSeparatorTextBorderSize(1);

        color(style, 0xFFFFFF, Text);
        color(style, 0xA0A0A0, TextDisabled);
        color(style, 0x000000, WindowBg, ScrollbarBg, DockingEmptyBg);
        color(style, 0x000000, PopupBg, MenuBarBg, TitleBg, TitleBgActive, TitleBgCollapsed,
                TabDimmed, TabDimmedSelected);
        color(style, 0x050505, FrameBg, Tab, TableHeaderBg);
        color(style, 0x00C8E8, Border, Separator, TableBorderStrong, ScrollbarGrab, ResizeGrip, TreeLines);
        color(style, 0x006274, TableBorderLight);
        style.setColor(TableRowBgAlt, 8, 24, 30, 255);

        // Keep the surfaces black and reserve the cyan for edges and focus states.
        color(style, 0x080808, Button);
        color(style, 0x101010, Header, TabSelected, PlotHistogram);
        color(style, 0x151515, FrameBgHovered, ButtonHovered, HeaderHovered, TabHovered);
        color(style, 0x242424, FrameBgActive, ButtonActive, HeaderActive);
        color(style, 0x00566A, TextSelectedBg);
        color(style, 0x00D7F5, CheckMark, InputTextCursor, TextLink, NavCursor, PlotLines,
                SliderGrab, ScrollbarGrabHovered, SeparatorHovered, ResizeGripHovered,
                TabSelectedOverline, NavWindowingHighlight);
        color(style, 0xFFFFFF, SliderGrabActive, ScrollbarGrabActive, SeparatorActive,
                ResizeGripActive, PlotLinesHovered, PlotHistogramHovered, DragDropTarget, UnsavedMarker);
        style.setColor(ModalWindowDimBg, 1, 4, 12, 192);
        style.setColor(NavWindowingDimBg, 1, 4, 12, 155);
    }

    private static void color(ImGuiStyle style, int rgb, int... slots) {
        for (int slot : slots)
            style.setColor(slot, rgb >> 16, (rgb >> 8) & 255, rgb & 255, 255);
    }
}
