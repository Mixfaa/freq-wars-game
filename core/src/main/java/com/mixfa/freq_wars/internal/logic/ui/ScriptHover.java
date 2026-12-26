package com.mixfa.freq_wars.internal.logic.ui;

import com.mixfa.freq_wars.internal.logic.code_execution.CodeExecutionSystem;
import com.mixfa.freq_wars.internal.logic.code_execution.CodeExecutionSystem.ElementDocumentation;
import imgui.ImGui;
import imgui.extension.texteditor.TextEditor;
import imgui.flag.ImGuiCol;
import imgui.flag.ImGuiChildFlags;
import imgui.flag.ImGuiWindowFlags;
import lombok.extern.slf4j.Slf4j;

import javax.lang.model.SourceVersion;
import java.util.HexFormat;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
final class ScriptHover {
    private static final double HOVER_DELAY = .45;
    private static final int MAX_SIGNATURES = 5;
    private static final int MAX_DOC_LENGTH = 850;
    private static final HexFormat WINDOW_ID = HexFormat.of().withUpperCase();
    private static final Pattern INLINE_TAG = Pattern.compile(
            "\\{@(?:code|literal)\\s+([^{}]+)}|\\{@link(?:plain)?\\s+(\\S+?)(?:\\s+([^{}]+))?}");

    private record Target(String source, int line, int wordEnd) {}
    private record Result(Target target, List<ElementDocumentation> docs) {}
    private record CallSite(String source, int position, int line, int column) {}
    private record SignatureResult(CallSite callSite, List<ElementDocumentation> docs) {}

    private final CodeExecutionSystem engine;
    private final String childWindowPrefix;
    private Target target;
    private double hoveredAt;
    private boolean requested;
    private CompletableFuture<Result> pending;
    private List<ElementDocumentation> docs = List.of();
    private CallSite callSite;
    private double callChangedAt;
    private CompletableFuture<SignatureResult> signaturePending;
    private List<ElementDocumentation> signatures = List.of();

    ScriptHover(CodeExecutionSystem engine, String childWindowPrefix) {
        this.engine = engine;
        this.childWindowPrefix = childWindowPrefix;
    }

    void render(TextEditor editor, int childId, String source, float right, float bottom, boolean overCode) {
        renderSignatureHelp(editor, childId, source, right, bottom);
        Target next = overCode ? wordAtMouse(editor, childId, source, right, bottom) : null;
        if (!Objects.equals(next, target)) {
            clear();
            target = next;
            hoveredAt = ImGui.getTime();
        }

        if (pending != null && pending.isDone()) {
            Result result = pending.join();
            pending = null;
            if (result.target == target) docs = result.docs;
        }
        if (target == null) return;
        if (!requested && pending == null && ImGui.getTime() - hoveredAt >= HOVER_DELAY) {
            Target query = target;
            int wordEnd = editor.getSectionText(0, 0, query.line, 0).length() + query.wordEnd;
            int position = documentationPosition(query.source, wordEnd);
            requested = true;
            pending = CompletableFuture.supplyAsync(() -> {
                var documentation = engine.documentation(query.source, position).stream()
                        .map(element -> new ElementDocumentation(element.signature(),
                                element.doc() == null ? null : displayText(element.doc()), element.activeParameterIndex()))
                        .toList();
                return new Result(query, documentation);
            })
                    .exceptionally(error -> {
                        log.debug("Could not get Java hover documentation", error);
                        return new Result(query, List.of());
                    });
        }
        if (!docs.isEmpty()) tooltip();
    }

    private void renderSignatureHelp(TextEditor editor, int childId, String source, float right, float bottom) {
        var position = editor.getMainCursorPosition();
        int offset = editor.getSectionText(0, 0, position.line, position.column).length();
        var current = new CallSite(source, offset, position.line, position.column);
        if (!Objects.equals(current, callSite)) {
            callSite = current;
            callChangedAt = ImGui.getTime();
            signatures = List.of();
        }
        if (signaturePending != null && signaturePending.isDone()) {
            var response = signaturePending.join();
            signaturePending = null;
            if (response.callSite.equals(callSite)) signatures = response.docs;
        }
        if (signaturePending == null && ImGui.getTime() - callChangedAt >= .12) {
            CallSite query = callSite;
            signaturePending = CompletableFuture.supplyAsync(() ->
                    new SignatureResult(query, engine.documentation(query.source, query.position)));
        }

        var active = signatures.stream().filter(doc -> doc.activeParameterIndex() >= 0).toList();
        if (active.isEmpty()) return;
        var window = imgui.internal.ImGui.findWindowByName(childWindowPrefix + WINDOW_ID.toHexDigits(childId));
        if (window.isNotValidPtr()) return;
        var origin = imgui.internal.ImGui.windowRectRelToAbs(window, 0, 0, 0, 0).min;
        float glyphWidth = editor.getGlyphWidth();
        float lineHeight = editor.getLineHeight();
        int gutter = Integer.toString(editor.getLineCount()).length() + 4;
        float x = origin.x + glyphWidth * (gutter + position.column - editor.getFirstVisibleColumn());
        float y = origin.y + lineHeight * (position.line - editor.getFirstVisibleLine()) + lineHeight;
        if (x >= right || y >= bottom) return;

        int visible = Math.min(3, active.size());
        float padding = ImGui.getStyle().getWindowPaddingY();
        float rowHeight = ImGui.getTextLineHeightWithSpacing();
        float width = Math.min(right - x, Math.max(280, ImGui.getIO().getDisplaySizeX() * .42f));
        float height = Math.min(bottom - y, rowHeight * visible + padding * 2);
        ImGui.setCursorScreenPos(x, y);
        ImGui.pushStyleColor(ImGuiCol.ChildBg, 15, 27, 45, 255);
        if (ImGui.beginChild("##signature-help", width, height, ImGuiChildFlags.Borders,
                ImGuiWindowFlags.NoFocusOnAppearing | ImGuiWindowFlags.NoNav)) {
            for (int index = 0; index < visible; index++) {
                var method = active.get(index);
                drawSignature(method.signature(), method.activeParameterIndex());
            }
        }
        ImGui.endChild();
        ImGui.popStyleColor();
    }

    static void drawSignature(String signature, int activeParameter) {
        int open = signature.indexOf('(');
        int close = signature.lastIndexOf(')');
        if (open < 0 || close < open) {
            ImGui.textUnformatted(signature);
            return;
        }
        ImGui.textUnformatted(signature.substring(0, open + 1));
        String parameters = signature.substring(open + 1, close);
        int start = 0;
        int parameter = 0;
        int genericDepth = 0;
        for (int index = 0; index <= parameters.length(); index++) {
            if (index < parameters.length()) {
                char ch = parameters.charAt(index);
                if (ch == '<') genericDepth++;
                else if (ch == '>') genericDepth--;
                if (ch != ',' || genericDepth > 0) continue;
            }
            if (parameter > 0) {
                ImGui.sameLine(0, 0);
                ImGui.textUnformatted(", ");
            }
            ImGui.sameLine(0, 0);
            if (parameter == activeParameter) {
                ImGui.pushStyleColor(ImGuiCol.Text, 255, 222, 120, 255);
                ImGui.textUnformatted(parameters.substring(start, index));
                ImGui.popStyleColor();
            } else {
                ImGui.textUnformatted(parameters.substring(start, index));
            }
            start = index + 1;
            parameter++;
        }
        ImGui.sameLine(0, 0);
        ImGui.textUnformatted(signature.substring(close));
    }

    private Target wordAtMouse(TextEditor editor, int childId, String source, float right, float bottom) {
        // BeginChild names the native editor window using the parent path and the child item ID.
        var window = imgui.internal.ImGui.findWindowByName(childWindowPrefix + WINDOW_ID.toHexDigits(childId));
        if (window.isNotValidPtr()) return null;
        float scrollbar = ImGui.getStyle().getScrollbarSize();
        if (ImGui.getMousePosX() >= right - (window.getScrollbarY() ? scrollbar : 0)
                || ImGui.getMousePosY() >= bottom - (window.getScrollbarX() ? scrollbar : 0)) return null;

        // The native window origin includes smooth scrolling and its window padding.
        var origin = imgui.internal.ImGui.windowRectRelToAbs(window, 0, 0, 0, 0).min;
        float glyphWidth = editor.getGlyphWidth();
        float lineHeight = editor.getLineHeight();
        if (glyphWidth <= 0 || lineHeight <= 0) return null;
        int line = (int) Math.floor((ImGui.getMousePosY() - origin.y) / lineHeight);
        int gutter = Integer.toString(editor.getLineCount()).length() + 4;
        int column = (int) Math.floor((ImGui.getMousePosX() - origin.x) / glyphWidth) - gutter;
        if (line < 0 || line >= editor.getLineCount() || column < 0) return null;
        int wordEnd = identifierEnd(editor.getLineText(line), column, editor.getTabSize());
        return wordEnd == -1 ? null : new Target(source, line, wordEnd);
    }

    static int identifierEnd(String line, int column, int tabSize) {
        int offset = 0;
        for (int cell = 0; offset < line.length();) {
            int ch = line.codePointAt(offset);
            cell += ch == '\t' ? tabSize - cell % tabSize : 1;
            if (column < cell) break;
            offset += Character.charCount(ch);
        }
        if (offset == line.length() || !Character.isJavaIdentifierPart(line.codePointAt(offset))) return -1;

        int start = offset;
        while (start > 0 && Character.isJavaIdentifierPart(line.codePointBefore(start)))
            start -= Character.charCount(line.codePointBefore(start));
        if (!Character.isJavaIdentifierStart(line.codePointAt(start))) return -1;

        int end = offset;
        while (end < line.length() && Character.isJavaIdentifierPart(line.codePointAt(end)))
            end += Character.charCount(line.codePointAt(end));
        return SourceVersion.isKeyword(line.substring(start, end)) ? -1 : end;
    }

    static int documentationPosition(String source, int wordEnd) {
        int next = wordEnd;
        while (next < source.length() && Character.isWhitespace(source.charAt(next))) next++;
        // JShell analyzes the prefix before the query position. Including '(' resolves method overloads.
        return next < source.length() && source.charAt(next) == '(' ? next + 1 : wordEnd;
    }

    private void tooltip() {
        ImGui.beginTooltip();
        ImGui.pushTextWrapPos(ImGui.getCursorPosX() + Math.min(550, ImGui.getIO().getDisplaySizeX() * .65f));
        boolean showedDoc = false;
        int visible = Math.min(MAX_SIGNATURES, docs.size());
        for (int i = 0; i < visible; i++) {
            var element = docs.get(i);
            ImGui.pushStyleColor(ImGuiCol.Text, 120, 222, 246, 255);
            ImGui.textUnformatted(element.signature());
            ImGui.popStyleColor();
            if (!showedDoc && element.doc() != null && !element.doc().isBlank()) {
                ImGui.textUnformatted(element.doc());
                showedDoc = true;
            }
        }
        if (visible < docs.size()) ImGui.textDisabled((docs.size() - visible) + " more overloads");
        ImGui.popTextWrapPos();
        ImGui.endTooltip();
    }

    static String displayText(String doc) {
        String plain = doc.replaceAll("(?i)<(?:br|/?p|/?pre|/li)\\b[^>]*>", "\n")
                .replaceAll("(?i)<li\\b[^>]*>", " • ")
                .replaceAll("(?i)</?(?:code|em|i|b|strong|a|ul|ol|dl|dt|dd|div|span|blockquote)\\b[^>]*>", "");
        plain = INLINE_TAG.matcher(plain).replaceAll(tag -> Matcher.quoteReplacement(
                tag.group(1) != null ? tag.group(1) : tag.group(3) != null ? tag.group(3) : tag.group(2)));
        plain = plain.replace("&lt;", "<").replace("&gt;", ">").replace("&amp;", "&")
                .replace("&quot;", "\"").replace("&nbsp;", " ").replace("&#39;", "'")
                .replaceAll("(?m)^[ \\t]+", "").replaceAll("\\n{3,}", "\n\n").strip();
        if (plain.length() <= MAX_DOC_LENGTH) return plain;
        int end = plain.lastIndexOf(' ', MAX_DOC_LENGTH);
        return plain.substring(0, end < MAX_DOC_LENGTH / 2 ? MAX_DOC_LENGTH : end).stripTrailing() + "…";
    }

    void clear() {
        target = null;
        requested = false;
        docs = List.of();
        callSite = null;
        signatures = List.of();
    }

    void dispose() {
        if (pending != null) pending.cancel(false);
        if (signaturePending != null) signaturePending.cancel(false);
    }
}
