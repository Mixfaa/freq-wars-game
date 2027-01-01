package com.mixfa.freq_wars.internal.logic.ui;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Vector3;
import com.mixfa.freq_wars.api.core.GameConstants;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.rendering.LinkPath;
import com.mixfa.freq_wars.internal.logic.rendering.LinkRouteEditor;
import com.mixfa.freq_wars.internal.logic.structure.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.wire.model.LinkRoutes;
import com.mixfa.freq_wars.internal.utils.Utils;
import imgui.ImDrawList;
import imgui.ImGui;

import java.util.Arrays;

/**
 * Allows the player to hover and drag connection lines (segments or 90-degree corners) to customize
 * how wires route across tile cell centers.
 */
final class WireEditController {
    @FunctionalInterface
    interface TileSelector {
        void select(int tileX, int tileY);
    }

    private enum HandleKind { CORNER, SEGMENT }

    private static final float DRAG_START_THRESHOLD_PX = 4f;
    private static final long DOUBLE_CLICK_MS = 350L;
    private static final float DOUBLE_CLICK_RADIUS_PX = 8f;

    private final SystemsContainer sc;
    private final OrthographicCamera camera;
    private final ImmutableArray<Entity> nodes;
    private final LinkPath hitPath = new LinkPath();
    private final LinkPath drawPath = new LinkPath();
    private final LinkPath checkPath = new LinkPath();
    private final Vector3 tempWorld = new Vector3();
    private final Vector3 tempScreen = new Vector3();
    private float[] screenX = new float[16];
    private float[] screenY = new float[16];

    // Hover state (refreshed each frame when not dragging)
    private boolean hasHover;
    private int hoverMinId;
    private int hoverMaxId;
    private boolean hoverBidirectional;
    private HandleKind hoverKind;
    private int hoverIndex;

    // Pending / active drag state
    private boolean pendingPress;
    private boolean dragging;
    private boolean consumingLeftClick;
    private int dragMinId;
    private int dragMaxId;
    private boolean dragBidirectional;
    private HandleKind dragKind;
    private int dragIndex;
    private boolean dragSplitMode;
    private int pressScreenX;
    private int pressScreenY;
    private int pressTileX;
    private int pressTileY;
    private int lastAppliedTileX;
    private int lastAppliedTileY;
    private int[] baseTilePath;
    private int[] previousCustomBends;

    // Double-click tracking for quick reset
    private long lastClickMs;
    private int lastClickMinId;
    private int lastClickMaxId;
    private int lastClickScreenX;
    private int lastClickScreenY;

    WireEditController(SystemsContainer sc) {
        this.sc = sc;
        this.camera = sc.camera();
        var engine = sc.mapSystem().getEngine();
        this.nodes = engine.getEntitiesFor(Family.all(StructureComponent.class, PositionComponent.class).get());
    }

    boolean isDragging() {
        return dragging;
    }

    boolean isConsumingLeftClick() {
        return consumingLeftClick || dragging || pendingPress;
    }

    void cancelIfDragging() {
        if (dragging) {
            restorePreviousRoute();
        }
        clearDragState();
        hasHover = false;
    }

    void update(boolean canInteract, TileSelector tileSelector) {
        consumingLeftClick = false;

        if (!canInteract) {
            cancelIfDragging();
            return;
        }

        boolean shiftHeld = Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT)
                || Gdx.input.isKeyPressed(Input.Keys.SHIFT_RIGHT);
        if (shiftHeld && !dragging && !pendingPress) {
            hasHover = false;
            return;
        }

        int mouseX = Gdx.input.getX();
        int mouseY = Gdx.input.getY();
        camera.unproject(tempWorld.set(mouseX, mouseY, 0));
        float worldX = tempWorld.x;
        float worldY = tempWorld.y;
        int tileX = (int) Math.floor(worldX / GameConstants.TILE_WIDTH);
        int tileY = (int) Math.floor(worldY / GameConstants.TILE_HEIGHT);

        if (pendingPress || dragging) {
            updateActiveGesture(mouseX, mouseY, tileX, tileY, tileSelector);
            return;
        }

        if (ImGui.getIO().getWantCaptureMouse() || !Utils.isInWorldBounds(tileX, tileY)) {
            hasHover = false;
            return;
        }

        // Clicking or hovering over a structure tile always prioritizes structure interaction.
        var hoveredEntity = sc.mapSystem().findEntity(tileX, tileY);
        if (hoveredEntity != null && StructureComponent.mapper.has(hoveredEntity)) {
            hasHover = false;
            return;
        }

        findHoveredWire(worldX, worldY);
        if (!hasHover) return;

        var routes = sc.networkModel().linkRoutes();
        if (Gdx.input.isKeyJustPressed(Input.Keys.FORWARD_DEL) || Gdx.input.isKeyJustPressed(Input.Keys.BACKSPACE)) {
            routes.remove(hoverMinId, hoverMaxId);
            return;
        }

        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            consumingLeftClick = true;
            long now = System.currentTimeMillis();
            boolean isDoubleClick = (now - lastClickMs) <= DOUBLE_CLICK_MS
                    && hoverMinId == lastClickMinId && hoverMaxId == lastClickMaxId
                    && Math.hypot(mouseX - lastClickScreenX, mouseY - lastClickScreenY) <= DOUBLE_CLICK_RADIUS_PX;
            lastClickMs = now;
            lastClickMinId = hoverMinId;
            lastClickMaxId = hoverMaxId;
            lastClickScreenX = mouseX;
            lastClickScreenY = mouseY;

            if (isDoubleClick && routes.hasCustomRoute(hoverMinId, hoverMaxId)) {
                routes.remove(hoverMinId, hoverMaxId);
                lastClickMs = 0L;
                return;
            }

            beginPendingPress(mouseX, mouseY, tileX, tileY);
        }
    }

    private void beginPendingPress(int mouseX, int mouseY, int tileX, int tileY) {
        var minNode = sc.networkModel().node(hoverMinId);
        var maxNode = sc.networkModel().node(hoverMaxId);
        if (minNode == null || maxNode == null) return;
        var aPos = PositionComponent.mapper.get(minNode.entity);
        var bPos = PositionComponent.mapper.get(maxNode.entity);
        if (aPos == null || bPos == null) return;

        var routes = sc.networkModel().linkRoutes();
        if (!hitPath.route(hoverMinId, aPos, hoverMaxId, bPos, routes)) return;

        pendingPress = true;
        dragging = false;
        dragMinId = hoverMinId;
        dragMaxId = hoverMaxId;
        dragBidirectional = hoverBidirectional;
        dragKind = hoverKind;
        dragIndex = hoverIndex;
        dragSplitMode = dragKind == HandleKind.SEGMENT
                && (Gdx.input.isKeyPressed(Input.Keys.CONTROL_LEFT) || Gdx.input.isKeyPressed(Input.Keys.CONTROL_RIGHT));
        pressScreenX = mouseX;
        pressScreenY = mouseY;
        pressTileX = tileX;
        pressTileY = tileY;
        lastAppliedTileX = Integer.MIN_VALUE;
        lastAppliedTileY = Integer.MIN_VALUE;
        baseTilePath = hitPath.copyTilePath();
        int[] existing = routes.get(dragMinId, dragMaxId);
        previousCustomBends = existing == null ? null : Arrays.copyOf(existing, existing.length);
    }

    private void updateActiveGesture(int mouseX, int mouseY, int tileX, int tileY, TileSelector tileSelector) {
        consumingLeftClick = true;

        var minNode = sc.networkModel().node(dragMinId);
        var maxNode = sc.networkModel().node(dragMaxId);
        if (minNode == null || maxNode == null || !areStillLinked(minNode, maxNode)) {
            clearDragState();
            return;
        }

        if (dragging && EscapeKeyInput.consumePress()) {
            restorePreviousRoute();
            clearDragState();
            return;
        }

        boolean leftHeld = Gdx.input.isButtonPressed(Input.Buttons.LEFT);
        if (!dragging) {
            float dist = (float) Math.hypot(mouseX - pressScreenX, mouseY - pressScreenY);
            if (leftHeld && (dist >= DRAG_START_THRESHOLD_PX || tileX != pressTileX || tileY != pressTileY)) {
                dragging = true;
                pendingPress = false;
            }
        }

        if (dragging) {
            int clampedX = Math.clamp(tileX, 0, GameConstants.WORLD_WIDTH - 1);
            int clampedY = Math.clamp(tileY, 0, GameConstants.WORLD_HEIGHT - 1);
            if (clampedX != lastAppliedTileX || clampedY != lastAppliedTileY) {
                applyDrag(minNode, maxNode, clampedX, clampedY);
                lastAppliedTileX = clampedX;
                lastAppliedTileY = clampedY;
            }
        }

        if (!leftHeld) {
            if (pendingPress && !dragging && Utils.isInWorldBounds(pressTileX, pressTileY)) {
                tileSelector.select(pressTileX, pressTileY);
            }
            clearDragState();
        }
    }

    private void applyDrag(StructureControlImpl minNode, StructureControlImpl maxNode, int targetX, int targetY) {
        var aPos = PositionComponent.mapper.get(minNode.entity);
        var bPos = PositionComponent.mapper.get(maxNode.entity);
        if (aPos == null || bPos == null) return;

        int[] edited;
        if (dragKind == HandleKind.CORNER) {
            edited = LinkRouteEditor.dragCorner(baseTilePath, dragIndex, targetX, targetY);
        } else if (dragSplitMode) {
            edited = LinkRouteEditor.splitSegment(baseTilePath, dragIndex, pressTileX, pressTileY, targetX, targetY);
        } else {
            edited = LinkRouteEditor.dragSegment(baseTilePath, dragIndex, targetX, targetY);
        }

        var routes = sc.networkModel().linkRoutes();
        if (checkPath.matchesDefaultRoute(aPos, bPos, edited)) {
            routes.remove(dragMinId, dragMaxId);
        } else {
            routes.set(dragMinId, dragMaxId, LinkRouteEditor.extractInteriorBends(edited));
        }
    }

    private void restorePreviousRoute() {
        sc.networkModel().linkRoutes().set(dragMinId, dragMaxId, previousCustomBends);
    }

    private void clearDragState() {
        pendingPress = false;
        dragging = false;
        baseTilePath = null;
        previousCustomBends = null;
    }

    private static boolean areStillLinked(StructureControlImpl a, StructureControlImpl b) {
        return a.ports().canSendTo(b) || b.ports().canSendTo(a);
    }

    private void findHoveredWire(float worldX, float worldY) {
        hasHover = false;
        float zoom = Math.max(1f, camera.zoom);
        float cornerRadius = 10f * zoom;
        float segmentRadius = 8f * zoom;
        float bestCornerDist = cornerRadius;
        float bestSegmentDist = segmentRadius;
        boolean foundCorner = false;

        var routes = sc.networkModel().linkRoutes();
        for (var node : nodes) {
            var source = StructureComponent.mapper.get(node).structControl;
            var a = PositionComponent.mapper.get(node);
            var outputs = source.ports().outputs();
            for (int i = 0; i < outputs.size(); i++) {
                var target = outputs.get(i);
                boolean bidirectional = target.ports().canSendTo(source);
                if (bidirectional && source.id() >= target.id()) continue;
                var b = PositionComponent.mapper.get(target.entity);
                if (b == null || LinkPath.areNeighbors(a, b)) continue;

                int minId, maxId;
                PositionComponent minPos, maxPos;
                if (source.id() <= target.id()) {
                    minId = source.id();
                    maxId = target.id();
                    minPos = a;
                    maxPos = b;
                } else {
                    minId = target.id();
                    maxId = source.id();
                    minPos = b;
                    maxPos = a;
                }

                if (!hitPath.route(minId, minPos, maxId, maxPos, routes)) continue;
                if (worldX < hitPath.minX() - cornerRadius || worldX > hitPath.maxX() + cornerRadius
                        || worldY < hitPath.minY() - cornerRadius || worldY > hitPath.maxY() + cornerRadius) continue;

                int points = hitPath.pointCount();
                for (int c = 1; c < points - 1; c++) {
                    float d = (float) Math.hypot(worldX - hitPath.x(c), worldY - hitPath.y(c));
                    if (d <= bestCornerDist) {
                        bestCornerDist = d;
                        foundCorner = true;
                        hasHover = true;
                        hoverMinId = minId;
                        hoverMaxId = maxId;
                        hoverBidirectional = bidirectional;
                        hoverKind = HandleKind.CORNER;
                        hoverIndex = c;
                    }
                }

                if (foundCorner) continue;

                for (int s = 0; s < points - 1; s++) {
                    float d = hitPath.distanceToSegment(worldX, worldY, s);
                    if (d <= bestSegmentDist) {
                        bestSegmentDist = d;
                        hasHover = true;
                        hoverMinId = minId;
                        hoverMaxId = maxId;
                        hoverBidirectional = bidirectional;
                        hoverKind = HandleKind.SEGMENT;
                        hoverIndex = s;
                    }
                }
            }
        }
    }

    void drawOverlay(float screenHeight) {
        if (!dragging && !hasHover) return;

        int minId = dragging ? dragMinId : hoverMinId;
        int maxId = dragging ? dragMaxId : hoverMaxId;
        boolean bidirectional = dragging ? dragBidirectional : hoverBidirectional;

        var minNode = sc.networkModel().node(minId);
        var maxNode = sc.networkModel().node(maxId);
        if (minNode == null || maxNode == null || !areStillLinked(minNode, maxNode)) return;
        var aPos = PositionComponent.mapper.get(minNode.entity);
        var bPos = PositionComponent.mapper.get(maxNode.entity);
        if (aPos == null || bPos == null) return;

        var routes = sc.networkModel().linkRoutes();
        if (!drawPath.route(minId, aPos, maxId, bPos, routes)) return;

        int count = drawPath.pointCount();
        ensureScreenCapacity(count);
        for (int i = 0; i < count; i++) {
            camera.project(tempScreen.set(drawPath.x(i), drawPath.y(i), 0));
            screenX[i] = tempScreen.x;
            screenY[i] = screenHeight - tempScreen.y;
        }

        ImDrawList draw = ImGui.getBackgroundDrawList();
        int wireColor = bidirectional ? 0xCCF5F55A : 0xCC55B8FF;
        float wireThickness = dragging ? 3.5f : 2.5f;
        for (int s = 0; s < count - 1; s++) {
            boolean activeSeg = !dragging && hoverKind == HandleKind.SEGMENT && hoverIndex == s;
            int color = activeSeg ? 0xF0FFFFFF : wireColor;
            draw.addLine(screenX[s], screenY[s], screenX[s + 1], screenY[s + 1], color, activeSeg ? 3.5f : wireThickness);
        }

        // Segment midpoint handles (make straight wires visibly draggable too)
        for (int s = 0; s < count - 1; s++) {
            float segScreenLen = (float) Math.hypot(screenX[s + 1] - screenX[s], screenY[s + 1] - screenY[s]);
            if (segScreenLen < 24f) continue;
            float mx = (screenX[s] + screenX[s + 1]) * 0.5f;
            float my = (screenY[s] + screenY[s + 1]) * 0.5f;
            boolean activeSeg = !dragging && hoverKind == HandleKind.SEGMENT && hoverIndex == s;
            float r = activeSeg ? 4.5f : 3.2f;
            draw.addCircleFilled(mx, my, r + 1.5f, 0xE60B1018);
            draw.addCircleFilled(mx, my, r, activeSeg ? 0xFFFFFFFF : wireColor);
        }

        // Corner handles at every 90-degree bend
        for (int c = 1; c < count - 1; c++) {
            boolean activeCorner = !dragging && hoverKind == HandleKind.CORNER && hoverIndex == c;
            float half = activeCorner ? 6f : 4.5f;
            float cx = screenX[c];
            float cy = screenY[c];
            draw.addRectFilled(cx - half - 1.5f, cy - half - 1.5f, cx + half + 1.5f, cy + half + 1.5f, 0xE60B1018);
            draw.addRectFilled(cx - half, cy - half, cx + half, cy + half, activeCorner ? 0xFFFFFFFF : wireColor);
        }

        // Snapped cell-center crosshair while actively dragging
        if (dragging && lastAppliedTileX != Integer.MIN_VALUE) {
            float snapWorldX = lastAppliedTileX * GameConstants.TILE_WIDTH + GameConstants.TILE_WIDTH_HALF;
            float snapWorldY = lastAppliedTileY * GameConstants.TILE_HEIGHT + GameConstants.TILE_HEIGHT_HALF;
            camera.project(tempScreen.set(snapWorldX, snapWorldY, 0));
            float sx = tempScreen.x;
            float sy = screenHeight - tempScreen.y;
            draw.addCircle(sx, sy, 7f, 0xDDFFFFFF, 16, 1.5f);
            draw.addCircleFilled(sx, sy, 2.5f, 0xFFFFFFFF);
        }

        String hint;
        if (dragging) {
            hint = dragSplitMode ? "Jogging wire  |  Esc cancel" : "Dragging wire  |  Esc cancel";
        } else if (routes.hasCustomRoute(minId, maxId)) {
            hint = "Drag to bend  |  Ctrl+Drag jog  |  Dbl-click reset";
        } else {
            hint = "Drag to bend  |  Ctrl+Drag jog";
        }

        float tw = ImGui.calcTextSizeX(hint);
        float th = ImGui.getTextLineHeight();
        float lx = Math.min(Gdx.input.getX() + 14f, Gdx.graphics.getWidth() - tw - 14f);
        float ly = Math.max(8f, Gdx.input.getY() + 18f);
        draw.addRectFilled(lx - 5f, ly - 3f, lx + tw + 5f, ly + th + 3f, 0xE0141822);
        draw.addText(lx, ly, 0xFFE6EDF7, hint);
    }

    private void ensureScreenCapacity(int needed) {
        if (needed <= screenX.length) return;
        int next = Math.max(needed, screenX.length * 2);
        screenX = Arrays.copyOf(screenX, next);
        screenY = Arrays.copyOf(screenY, next);
    }
}
