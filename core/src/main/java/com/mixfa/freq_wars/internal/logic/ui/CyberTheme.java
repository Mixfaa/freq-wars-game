package com.mixfa.freq_wars.internal.logic.ui;

import imgui.ImGui;
import imgui.ImGuiStyle;

import static imgui.flag.ImGuiCol.*;

public final class CyberTheme {
    private CyberTheme() {}

    public static void apply() {
        var style = ImGui.getStyle();
        style.setFramePadding(9, 6);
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

        color(style, 0xF1FAFF, Text);
        color(style, 0xA4BBD0, TextDisabled);
        color(style, 0x060B15, WindowBg, ScrollbarBg, DockingEmptyBg);
        color(style, 0x0B1425, PopupBg, MenuBarBg, TitleBg, TitleBgCollapsed, TabDimmed);
        color(style, 0x102339, FrameBg, Tab, TableHeaderBg);
        color(style, 0x10394D, TitleBgActive, TabDimmedSelected);
        color(style, 0x467C94, Border, Separator, TableBorderStrong, ScrollbarGrab, ResizeGrip, TreeLines);
        color(style, 0x213C52, TableBorderLight);
        style.setColor(TableRowBgAlt, 65, 189, 255, 18);

        // Keep fills dark enough for white labels, including progress bar overlays.
        color(style, 0x15374F, Button);
        color(style, 0x005C68, Header, TabSelected, PlotHistogram);
        color(style, 0x174E72, FrameBgHovered, ButtonHovered, HeaderHovered, TabHovered);
        color(style, 0x593989, FrameBgActive, ButtonActive, HeaderActive, TextSelectedBg);
        color(style, 0x41F5EB, CheckMark, InputTextCursor, TextLink, NavCursor, PlotLines,
                SliderGrab, ScrollbarGrabHovered, SeparatorHovered, ResizeGripHovered,
                TabSelectedOverline, NavWindowingHighlight);
        color(style, 0xFF73DB, SliderGrabActive, ScrollbarGrabActive, SeparatorActive,
                ResizeGripActive, PlotLinesHovered, PlotHistogramHovered, DragDropTarget, UnsavedMarker);
        style.setColor(ModalWindowDimBg, 1, 4, 12, 192);
        style.setColor(NavWindowingDimBg, 1, 4, 12, 155);
    }

    private static void color(ImGuiStyle style, int rgb, int... slots) {
        for (int slot : slots)
            style.setColor(slot, rgb >> 16, (rgb >> 8) & 255, rgb & 255, 255);
    }
}
