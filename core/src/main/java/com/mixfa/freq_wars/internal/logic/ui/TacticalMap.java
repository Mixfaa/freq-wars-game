package com.mixfa.freq_wars.internal.logic.ui;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.internal.logic.map.District;
import com.mixfa.freq_wars.internal.logic.map.component.OutpostComponent;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.Disposable;
import com.mixfa.freq_wars.internal.logic.enemy.component.EnemyComponent;
import com.mixfa.freq_wars.internal.logic.navigation.NavigationGrid;
import com.mixfa.freq_wars.internal.logic.player.component.PlayerComponent;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.map.WorldMapTile;
import com.mixfa.freq_wars.internal.logic.ui.contextmenu.ProductionTreeTable;
import imgui.ImGui;
import imgui.flag.ImGuiMouseButton;
import imgui.flag.ImGuiWindowFlags;

import static com.mixfa.freq_wars.api.core.GameConstants.*;

final class TacticalMap implements Disposable {
    private final SystemsContainer sc;
    private final ImmutableArray<Entity> contacts;
    private final ImmutableArray<Entity> players;
    private NavigationGrid terrain;
    private Texture background;

    TacticalMap(SystemsContainer sc) {
        this.sc = sc;
        var engine = sc.mapSystem().getEngine();
        contacts = engine.getEntitiesFor(Family.all(PositionComponent.class)
                .one(EnemyComponent.class, StructureComponent.class).get());
        players = engine.getEntitiesFor(Family.all(PositionComponent.class, PlayerComponent.class).get());
    }

    private void rebuild() {
        var world = sc.mapSystem().getWorldMap();
        var pixels = new Pixmap(WORLD_WIDTH, WORLD_HEIGHT, Pixmap.Format.RGBA8888);
        try {
            for (int x = 0; x < WORLD_WIDTH; x++) {
                for (int y = 0; y < WORLD_HEIGHT; y++) {
                    int color = switch (world[x][y]) {
                        case WorldMapTile.Obstacle _ -> 0x776860ff;
                        case WorldMapTile.EnemySpawner _ -> 0xff5252ff;
                        case WorldMapTile.EmptyTile _ -> 0x252b36ff;
                        case WorldMapTile.OreDeposit ore -> switch (ore.oreType) {
                            case RAW_TRAFFIC -> 0x499efcff;
                            case EXECUTABLE_CODE -> 0x47d792ff;
                            case SEALED_IDENTITIES -> 0xd970faff;
                            case CRYPTO_HASH -> 0xf5bc39ff;
                            default -> 0xf78249ff;
                        };
                    };
                    pixels.drawPixel(x, WORLD_HEIGHT - 1 - y, color);
                }
            }
            if (background == null) background = new Texture(pixels);
            else background.draw(pixels, 0, 0);
            terrain = sc.mapSystem().getWorldMapComponent().navigation();
        } finally {
            pixels.dispose();
        }
    }

    void render(UIRenderingSystem ui, boolean interactive) {
        if (terrain != sc.mapSystem().getWorldMapComponent().navigation()) rebuild();
        float size = Math.clamp(Gdx.graphics.getHeight() * .22f, 128, 240);
        ImGui.setNextWindowPos(Gdx.graphics.getWidth() - size - 30, 12);
        ImGui.begin("###tactical", ImGuiWindowFlags.NoDecoration | ImGuiWindowFlags.AlwaysAutoResize);
        ImGui.image(background.getTextureObjectHandle(), size, size);
        float left = ImGui.getItemRectMinX(), top = ImGui.getItemRectMinY();
        float sx = size / (WORLD_WIDTH * TILE_WIDTH), sy = size / (WORLD_HEIGHT * TILE_HEIGHT);
        var draw = ImGui.getWindowDrawList();
        draw.pushClipRect(left, top, left + size, top + size, true);
        for (var district : District.values()) {
            float x = left + (district.x + .5f) * size / WORLD_WIDTH;
            float y = top + size - (district.y + .5f) * size / WORLD_HEIGHT;
            float r = (District.RADIUS + .5f) * size / WORLD_WIDTH;
            boolean online = OutpostComponent.online(sc.mapSystem().getEngine(), district);
            draw.addRect(x - r, y - r, x + r, y + r, online ? 0xff88ff55 : 0xff63bfff);
        }
        int enemies = 0;
        for (var entity : contacts) {
            var pos = PositionComponent.mapper.get(entity);
            boolean hostile = EnemyComponent.mapper.has(entity);
            if (hostile) enemies++;
            float x = left + pos.x * sx, y = top + size - pos.y * sy;
            draw.addRectFilled(x - 2, y - 2, x + 2, y + 2, hostile ? 0xff5353ff : 0xffefff64);
        }
        for (var player : players) {
            var pos = PositionComponent.mapper.get(player);
            float px = left + pos.x * sx, py = top + size - pos.y * sy;
            draw.addCircleFilled(px, py, 4f, 0xff10141c);
            draw.addCircleFilled(px, py, 2.8f, 0xff44f0ff);
        }
        var camera = sc.camera();
        float x = left + camera.position.x * sx, y = top + size - camera.position.y * sy;
        float w = camera.viewportWidth * camera.zoom * sx / 2, h = camera.viewportHeight * camera.zoom * sy / 2;
        draw.addRect(x - w, y - h, x + w, y + h, 0xddffffff);
        draw.popClipRect();
        if (interactive && ImGui.isItemHovered()) {
            int tileX = Math.clamp((int) ((ImGui.getMousePosX() - left) * WORLD_WIDTH / size), 0, WORLD_WIDTH - 1);
            int tileY = Math.clamp(WORLD_HEIGHT - 1 - (int) ((ImGui.getMousePosY() - top) * WORLD_HEIGHT / size), 0, WORLD_HEIGHT - 1);
            if (ImGui.isMouseClicked(ImGuiMouseButton.Left) || ImGui.isMouseDragging(ImGuiMouseButton.Left))
                ui.focus(tileX, tileY);
            var district = District.at(tileX, tileY);
            var tile = sc.mapSystem().getWorldMap()[tileX][tileY];
            ImGui.beginTooltip();
            ImGui.textUnformatted("Tile (" + tileX + ", " + tileY + ")");
            if (district != null) {
                boolean online = OutpostComponent.online(sc.mapSystem().getEngine(), district);
                ImGui.textUnformatted(district.title + " (" + (online ? "Online" : "Offline") + ")");
            }
            if (tile instanceof WorldMapTile.OreDeposit ore)
                ImGui.textUnformatted("Deposit: " + ProductionTreeTable.label(ore.oreType));
            else if (tile instanceof WorldMapTile.EnemySpawner)
                ImGui.textColored(255, 110, 110, 255, "Enemy spawner");
            ImGui.endTooltip();
        }
        ImGui.textUnformatted("Hostiles   " + enemies);
        ImGui.end();
    }

    @Override
    public void dispose() {
        if (background != null) background.dispose();
    }
}
