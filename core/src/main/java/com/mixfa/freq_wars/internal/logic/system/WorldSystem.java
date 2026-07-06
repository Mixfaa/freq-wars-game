package com.mixfa.freq_wars.internal.logic.system;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.EntitySystem;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.mixfa.freq_wars.internal.logic.component.TileComponent;
import com.mixfa.freq_wars.internal.logic.component.WorldMapComponent;
import com.mixfa.freq_wars.api.model.WorldMapComponentType;
import com.mixfa.freq_wars.internal.logic.model.WorldStatus;
import com.mixfa.freq_wars.internal.logic.world.WorldGenerator;
import com.mixfa.freq_wars.internal.utils.GameConstants;
import com.mixfa.freq_wars.internal.utils.Utils;

public class WorldSystem extends EntitySystem {
    private final ShapeRenderer shapeRenderer;
    private final OrthographicCamera camera;
    private final Entity worldMapEntity = new Entity() {{
        add(new WorldMapComponent());
    }};

    public WorldSystem(OrthographicCamera camera, ShapeRenderer shapeRenderer) {
        super(0);
        this.shapeRenderer = shapeRenderer;
        this.camera = camera;
    }

    @Override
    public void addedToEngine(Engine engine) {
        engine.addEntity(worldMapEntity);
        WorldGenerator.generateWorld(this);
    }

    public WorldStatus getStatus(int x, int y) {
        Utils.checkPos(x, y);
        var world = WorldMapComponent.mapper.get(worldMapEntity).worldMap;

        var mapClean = true;
        var mapType = WorldMapComponentType.EMPTY;
        Entity mapEntity = null;

        if (world[x][y] != WorldMapComponentType.EMPTY) {
            mapType = world[x][y];
            mapClean = false;
        }

        for (Entity entity : getEngine().getEntitiesFor(TileComponent.family)) {
            var transformComp = TileComponent.mapper.get(entity);
            if (transformComp.x == x && transformComp.y == y) {
                mapEntity = entity;
                break;
            }
        }

        var entityClean = mapEntity == null;

        return new WorldStatus(x, y, mapClean && entityClean, mapClean, entityClean, mapType, mapEntity);
    }

    private void renderMap(WorldMapComponent worldMapComponent, float deltaTime) {
        camera.update();
        shapeRenderer.setProjectionMatrix(camera.combined);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        int startX = Math.max(0, (int) ((camera.position.x - (camera.viewportWidth * camera.zoom) / 2) / GameConstants.TILE_WIDTH));
        int startY = Math.max(0, (int) ((camera.position.y - (camera.viewportHeight * camera.zoom) / 2) / GameConstants.TILE_HEIGHT));
        int endX = Math.min(GameConstants.WORLD_WIDTH, (int) ((camera.position.x + (camera.viewportWidth * camera.zoom) / 2) / GameConstants.TILE_WIDTH) + 1);
        int endY = Math.min(GameConstants.WORLD_HEIGHT, (int) ((camera.position.y + (camera.viewportHeight * camera.zoom) / 2) / GameConstants.TILE_HEIGHT) + 1);

        for (int x = startX; x < endX; x++) {
            for (int y = startY; y < endY; y++) {
                var type = worldMapComponent.worldMap[x][y];
                shapeRenderer.setColor(
                        type.colorRed(),
                        type.coloGreen(),
                        type.colorBlue(),
                        type.colorAlpha()
                );
                shapeRenderer.rect((x * GameConstants.TILE_WIDTH) + 1, (y * GameConstants.TILE_HEIGHT) + 1, GameConstants.TILE_WIDTH - 2, GameConstants.TILE_HEIGHT - 2);
            }
        }

        shapeRenderer.end();
    }

    @Override
    public void update(float deltaTime) {
        for (Entity entity : this.getEngine().getEntitiesFor(WorldMapComponent.family)) {
            var worldMapComponent = WorldMapComponent.mapper.get(entity);
            renderMap(worldMapComponent, deltaTime);
        }
        super.update(deltaTime);
    }
}
