package com.mixfa.freq_wars.internal.logic.ui;

import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.mixfa.freq_wars.internal.logic.player.PlayerSystem;
import com.mixfa.freq_wars.internal.logic.structure.MapSystem;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.ui.contextmenu.InventoryMenu;
import com.mixfa.freq_wars.internal.utils.Utils;
import imgui.ImGui;

import static com.mixfa.freq_wars.api.core.GameConstants.TILE_HEIGHT;
import static com.mixfa.freq_wars.api.core.GameConstants.TILE_WIDTH;

final class TransferPopup {
    private final SystemsContainer sc;
    private final PlayerSystem player;
    private final Vector3 cursor = new Vector3();
    private final Rectangle bounds = new Rectangle();
    private Entity target;
    private InventoryMenu menu;
    private int tileX, tileY;
    private float linger;

    TransferPopup(SystemsContainer sc) {
        this.sc = sc;
        player = sc.mapSystem().getEngine().getSystem(PlayerSystem.class);
    }

    void render(boolean interactive) {
        if (!interactive || Gdx.input.isButtonPressed(Input.Buttons.RIGHT)) {
            target = null;
            return;
        }
        int mx = Gdx.input.getX(), my = Gdx.input.getY();
        if (target != null && (sc.mapSystem().findEntity(tileX, tileY) != target
                || !StructureComponent.mapper.has(target) || !player.inTransferRange(target))) {
            target = null;
        }

        // Keep the original target while crossing into the window, even over another building.
        if (target != null && bounds.contains(mx, my)) {
            linger = .18f;
        } else if (ImGui.getIO().getWantCaptureMouse()) {
            target = null;
        } else {
            sc.camera().unproject(cursor.set(mx, my, 0));
            var hovered = nearbyStructure(sc.mapSystem(), cursor.x, cursor.y, 5 * sc.camera().zoom);
            if (hovered != null && player.inTransferRange(hovered)) {
                if (hovered != target) {
                    target = hovered;
                    var position = PositionComponent.mapper.get(target);
                    tileX = position.tilePosX();
                    tileY = position.tilePosY();
                    menu = new InventoryMenu(sc, tileX, tileY);
                }
                linger = .18f;
            } else if ((linger -= Gdx.graphics.getDeltaTime()) <= 0) {
                target = null;
            }
        }
        if (target == null) return;

        var pos = PositionComponent.mapper.get(target);
        var camera = sc.camera();
        camera.project(cursor.set(pos.x - TILE_WIDTH / 2f, pos.y - TILE_HEIGHT / 2f, 0));
        float left = cursor.x, bottom = cursor.y;
        camera.project(cursor.set(pos.x - TILE_WIDTH / 2f + pos.width, pos.y - TILE_HEIGHT / 2f + pos.height, 0));
        int height = Gdx.graphics.getHeight();
        place(bounds, left, cursor.x, height - cursor.y, height - bottom, Gdx.graphics.getWidth(), height);
        menu.renderHover(target, bounds.x, bounds.y, bounds.width, bounds.height);
    }

    private static Entity nearbyStructure(MapSystem map, float x, float y, float margin) {
        int tx = (int) Math.floor(x / TILE_WIDTH);
        int ty = (int) Math.floor(y / TILE_HEIGHT);
        float bestSquared = margin * margin;
        Entity closest = null;
        for (int i = tx - 1; i <= tx + 1; i++) {
            for (int j = ty - 1; j <= ty + 1; j++) {
                if (!Utils.isInWorldBounds(i, j)) continue;
                float dx = x - Math.clamp(x, i * TILE_WIDTH, (i + 1) * TILE_WIDTH);
                float dy = y - Math.clamp(y, j * TILE_HEIGHT, (j + 1) * TILE_HEIGHT);
                float distanceSquared = dx * dx + dy * dy;
                if (distanceSquared > bestSquared) continue;
                var entity = map.findEntity(i, j, StructureComponent.mapper::has);
                if (entity == null) continue;
                if (i == tx && j == ty) return entity;
                closest = entity;
                bestSquared = distanceSquared;
            }
        }
        return closest;
    }

    static void place(Rectangle bounds, float left, float right, float top, float bottom,
                      int screenWidth, int screenHeight) {
        float width = Math.min(550, screenWidth);
        float height = Math.min(285, screenHeight);
        float x = screenWidth - right >= left ? right : left - width;
        float y = (top + bottom - height) / 2;
        if (left < width && screenWidth - right < width) {
            x = (left + right - width) / 2;
            y = screenHeight - bottom >= top ? bottom : top - height;
        }
        bounds.set(Math.clamp(x, 0, screenWidth - width),
                Math.clamp(y, 0, screenHeight - height), width, height);
    }
}
