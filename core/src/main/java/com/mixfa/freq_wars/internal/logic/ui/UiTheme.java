package com.mixfa.freq_wars.internal.logic.ui;

import imgui.ImGui;
import imgui.ImGuiStyle;

import java.util.Locale;

import static imgui.flag.ImGuiCol.*;

public enum UiTheme {
    CYBER(
        "cyber",
        "Cyber",
        "Pitch-black surfaces with high-contrast cyan edges and sharp geometry.",
        new Spec(
            0xFFFFFF, 0xA0A0A0,
            0x000000, 0x000000, 0x050505,
            0x00C8E8, 0x006274, rgba(8, 24, 30, 255),
            0x080808, 0x101010, 0x151515, 0x242424,
            0x00566A, 0x00D7F5, 0xFFFFFF,
            rgba(1, 4, 12, 192), rgba(1, 4, 12, 155),
            6f, 4f, 2f, 1f, 1f, 0f, 0f, 0f, 1f
        )
    ),
    AMBER_TERMINAL(
        "amber-terminal",
        "Amber Terminal",
        "Warm foundry CRT charcoal with glowing amber borders and highlights.",
        new Spec(
            0xF7EAD7, 0x9C8A74,
            0x0B0907, 0x110E0B, 0x17120D,
            0xE69A28, 0x6E4812, rgba(36, 25, 12, 255),
            0x1E160F, 0x2B1F13, 0x362616, 0x4A341C,
            0x6E4714, 0xFFB84D, 0xFFF2D6,
            rgba(10, 7, 4, 192), rgba(10, 7, 4, 155),
            6f, 4f, 2f, 1f, 1f, 0f, 0f, 0f, 1f
        )
    ),
    PHOSPHOR_GREEN(
        "phosphor-green",
        "Phosphor Green",
        "Classic oscilloscope console in obsidian dark with emerald accents.",
        new Spec(
            0xE6F7EC, 0x7A9C86,
            0x040B07, 0x07120C, 0x0B1911,
            0x22C55E, 0x145C30, rgba(10, 32, 20, 255),
            0x0E2116, 0x143020, 0x1B3E29, 0x245236,
            0x14532D, 0x4ADE80, 0xDCFCE7,
            rgba(2, 10, 6, 192), rgba(2, 10, 6, 155),
            6f, 4f, 2f, 1f, 1f, 0f, 0f, 0f, 1f
        )
    ),
    NORDIC_SLATE(
        "nordic-slate",
        "Nordic Slate",
        "Soft cool-slate panels with frost-blue highlights and rounded edges.",
        new Spec(
            0xECEFF4, 0x94A0B4,
            0x1E2430, 0x232A38, 0x2A3242,
            0x5E81AC, 0x3B475C, rgba(40, 48, 64, 255),
            0x2E3748, 0x384357, 0x435068, 0x4C5C78,
            0x3B5978, 0x88C0D0, 0xE5F4F8,
            rgba(18, 22, 30, 185), rgba(18, 22, 30, 145),
            7f, 5f, 4f, 3f, 3f, 3f, 4f, 4f, 1f
        )
    ),
    CRIMSON_OPS(
        "crimson-ops",
        "Crimson Ops",
        "Tactical high-contrast stealth interface with crimson warning edges.",
        new Spec(
            0xF5E9EB, 0x9E8186,
            0x0D080A, 0x140B0E, 0x1A0F13,
            0xD93848, 0x6B1C25, rgba(38, 15, 20, 255),
            0x221217, 0x311920, 0x3F2029, 0x542935,
            0x6E1E2B, 0xFF5A67, 0xFFE4E6,
            rgba(12, 5, 8, 192), rgba(12, 5, 8, 155),
            6f, 4f, 2f, 1f, 1f, 0f, 0f, 0f, 1f
        )
    ),
    MIDNIGHT_VIOLET(
        "midnight-violet",
        "Midnight Violet",
        "Deep indigo-violet workspace with lavender accents and smooth corners.",
        new Spec(
            0xEFEAF8, 0x9B90B5,
            0x13111C, 0x181524, 0x201C30,
            0x8B5CF6, 0x47347A, rgba(34, 28, 54, 255),
            0x252038, 0x312A4A, 0x3D345C, 0x4D4173,
            0x4C3285, 0xA78BFA, 0xF5F0FF,
            rgba(11, 9, 18, 192), rgba(11, 9, 18, 155),
            7f, 5f, 4f, 3f, 3f, 3f, 4f, 4f, 1f
        )
    ),
    PAPER_LIGHT(
        "paper-light",
        "Paper Light",
        "Bright high-legibility daylight palette with crisp steel-blue accents.",
        new Spec(
            0x111827, 0x64748B,
            0xF2F4F8, 0xE6EBF2, 0xFFFFFF,
            0x0284C7, 0xCBD5E1, rgba(232, 237, 245, 255),
            0xE2E8F0, 0xD3DFEE, 0xCBD8E8, 0xB6CAE0,
            0xBAE6FD, 0x0284C7, 0x0369A1,
            rgba(15, 23, 42, 95), rgba(15, 23, 42, 75),
            7f, 5f, 4f, 3f, 3f, 3f, 4f, 4f, 1f
        )
    );

    public record Rgba(int r, int g, int b, int a) {
        public int toImU32() {
            return (a << 24) | (b << 16) | (g << 8) | r;
        }
    }

    public record Spec(
        int text,
        int textDisabled,
        int windowBg,
        int surfaceBg,
        int frameBg,
        int border,
        int borderLight,
        Rgba tableRowAlt,
        int button,
        int header,
        int hovered,
        int active,
        int textSelectedBg,
        int accent,
        int activeHighlight,
        Rgba modalDimBg,
        Rgba navDimBg,
        float framePaddingX,
        float framePaddingY,
        float frameRounding,
        float grabRounding,
        float scrollbarRounding,
        float tabRounding,
        float windowRounding,
        float popupRounding,
        float borderSize
    ) {}

    private final String id;
    private final String displayName;
    private final String description;
    private final Spec spec;

    UiTheme(String id, String displayName, String description, Spec spec) {
        this.id = id;
        this.displayName = displayName;
        this.description = description;
        this.spec = spec;
    }

    public String id() {
        return id;
    }

    public String displayName() {
        return displayName;
    }

    public String description() {
        return description;
    }

    public Spec spec() {
        return spec;
    }

    public int[] previewSwatchesRgb() {
        return new int[]{spec.windowBg, spec.frameBg, spec.border, spec.accent, spec.text};
    }

    public static UiTheme fromId(String id) {
        if (id == null || id.isBlank()) return CYBER;
        String normalized = id.trim().toLowerCase(Locale.ROOT);
        for (var theme : values()) {
            if (theme.id.equals(normalized) || theme.name().toLowerCase(Locale.ROOT).equals(normalized)) {
                return theme;
            }
        }
        return CYBER;
    }

    public void apply() {
        apply(ImGui.getStyle());
    }

    public void apply(ImGuiStyle style) {
        style.setFramePadding(spec.framePaddingX, spec.framePaddingY);
        style.setFrameRounding(spec.frameRounding);
        style.setGrabRounding(spec.grabRounding);
        style.setScrollbarRounding(spec.scrollbarRounding);
        style.setTabRounding(spec.tabRounding);
        style.setWindowRounding(spec.windowRounding);
        style.setPopupRounding(spec.popupRounding);
        style.setFrameBorderSize(spec.borderSize);
        style.setWindowBorderSize(spec.borderSize);
        style.setPopupBorderSize(spec.borderSize);
        style.setSeparatorTextBorderSize(spec.borderSize);

        color(style, spec.text, Text);
        color(style, spec.textDisabled, TextDisabled);
        color(style, spec.windowBg, WindowBg, ScrollbarBg, DockingEmptyBg);
        color(style, spec.surfaceBg, PopupBg, MenuBarBg, TitleBg, TitleBgActive, TitleBgCollapsed,
                TabDimmed, TabDimmedSelected);
        color(style, spec.frameBg, FrameBg, Tab, TableHeaderBg);
        color(style, spec.border, Border, Separator, TableBorderStrong, ScrollbarGrab, ResizeGrip, TreeLines);
        color(style, spec.borderLight, TableBorderLight);
        setRgba(style, TableRowBgAlt, spec.tableRowAlt);

        color(style, spec.button, Button);
        color(style, spec.header, Header, TabSelected, PlotHistogram);
        color(style, spec.hovered, FrameBgHovered, ButtonHovered, HeaderHovered, TabHovered);
        color(style, spec.active, FrameBgActive, ButtonActive, HeaderActive);
        color(style, spec.textSelectedBg, TextSelectedBg);
        color(style, spec.accent, CheckMark, InputTextCursor, TextLink, NavCursor, PlotLines,
                SliderGrab, ScrollbarGrabHovered, SeparatorHovered, ResizeGripHovered,
                TabSelectedOverline, NavWindowingHighlight);
        color(style, spec.activeHighlight, SliderGrabActive, ScrollbarGrabActive, SeparatorActive,
                ResizeGripActive, PlotLinesHovered, PlotHistogramHovered, DragDropTarget, UnsavedMarker);
        setRgba(style, ModalWindowDimBg, spec.modalDimBg);
        setRgba(style, NavWindowingDimBg, spec.navDimBg);
    }

    public static int rgbToImU32(int rgb) {
        int r = (rgb >> 16) & 255;
        int g = (rgb >> 8) & 255;
        int b = rgb & 255;
        return (255 << 24) | (b << 16) | (g << 8) | r;
    }

    private static Rgba rgba(int r, int g, int b, int a) {
        return new Rgba(r, g, b, a);
    }

    private static void setRgba(ImGuiStyle style, int slot, Rgba rgba) {
        style.setColor(slot, rgba.r, rgba.g, rgba.b, rgba.a);
    }

    private static void color(ImGuiStyle style, int rgb, int... slots) {
        int r = (rgb >> 16) & 255;
        int g = (rgb >> 8) & 255;
        int b = rgb & 255;
        for (int slot : slots) {
            style.setColor(slot, r, g, b, 255);
        }
    }
}
