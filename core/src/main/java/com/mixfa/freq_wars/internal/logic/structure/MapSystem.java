package com.mixfa.freq_wars.internal.logic.structure;

import com.badlogic.ashley.core.*;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.mixfa.freq_wars.api.model.GameConstants;
import com.mixfa.freq_wars.api.model.GameException;
import com.mixfa.freq_wars.internal.logic.core.function.StructureFinder;
import com.mixfa.freq_wars.internal.logic.core.function.StructureHandler;
import com.mixfa.freq_wars.internal.logic.core.function.StructureHandlerResult;
import com.mixfa.freq_wars.internal.logic.position.PositionType;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.WorldMapComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.WorldMapTile;
import com.mixfa.freq_wars.internal.utils.Utils;
import com.mixfa.freq_wars.internal.utils.Vector2i;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Predicate;

@Slf4j
public class MapSystem extends EntitySystem implements EntityListener {
    private final ShapeRenderer shapeRenderer;
    private final OrthographicCamera camera;
    @Getter
    private final WorldMapComponent worldMapComponent = new WorldMapComponent();
    private final Entity worldMapEntity = new Entity() {
        {
            add(worldMapComponent);
        }
    };
    private static final Family structTileFamily = Family.all(StructureComponent.class, PositionComponent.class).get();

    public MapSystem(ShapeRenderer shapeRenderer, OrthographicCamera camera) {
        this.shapeRenderer = shapeRenderer;
        this.camera = camera;
    }

    public WorldMapTile[][] getWorldMap() {
        return worldMapComponent.worldMap;
    }

    @Override
    public void addedToEngine(Engine engine) {
        engine.addEntity(worldMapEntity);
        engine.addEntityListener(this);
        WorldGenerator.generateWorld(this, Utils.random.nextInt());
    }

    public boolean canDeployOnTile(int x, int y) {
        Utils.checkPos(x, y);
        return worldMapComponent.worldMap[x][y].canPlaceStructure();
    }

    public void checkTileForDeployment(int x, int y) {
        if (!canDeployOnTile(x, y))
            throw new GameException("Cannot deploy structure at " + x + ", " + y);
    }

    public WorldStatus getStatus(int x, int y) {
        Utils.checkPos(x, y);
        var world = WorldMapComponent.mapper.get(worldMapEntity).worldMap;

        var mapClean = true;
        WorldMapTile mapType = WorldMapTile.empty();
        Entity mapEntity = null;

        if (!world[x][y].isEmpty()) {
            mapType = world[x][y];
            mapClean = false;
        }

        mapEntity = this.findEntity(x, y);

        var entityClean = mapEntity == null;

        return new WorldStatus(x, y, mapClean && entityClean, mapClean, entityClean, mapType, mapEntity);
    }

    private void renderMap(WorldMapComponent worldMapComponent, float deltaTime) {
        camera.update();
        shapeRenderer.setProjectionMatrix(camera.combined);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        int startX = Math.max(0,
                (int) ((camera.position.x - (camera.viewportWidth * camera.zoom) / 2) / GameConstants.TILE_WIDTH));
        int startY = Math.max(0,
                (int) ((camera.position.y - (camera.viewportHeight * camera.zoom) / 2) / GameConstants.TILE_HEIGHT));
        int endX = Math.min(GameConstants.WORLD_WIDTH,
                (int) ((camera.position.x + (camera.viewportWidth * camera.zoom) / 2) / GameConstants.TILE_WIDTH) + 1);
        int endY = Math.min(GameConstants.WORLD_HEIGHT,
                (int) ((camera.position.y + (camera.viewportHeight * camera.zoom) / 2) / GameConstants.TILE_HEIGHT)
                        + 1);

        for (int x = startX; x < endX; x++) {
            for (int y = startY; y < endY; y++) {
                var type = worldMapComponent.worldMap[x][y];
                shapeRenderer.setColor(type.color());
                shapeRenderer.rect((x * GameConstants.TILE_WIDTH) + 1, (y * GameConstants.TILE_HEIGHT) + 1,
                        GameConstants.TILE_WIDTH - 2, GameConstants.TILE_HEIGHT - 2);
            }
        }

        shapeRenderer.end();
    }

    @Override
    public void update(float deltaTime) {
        var worldMapEntities = this.getEngine().getEntitiesFor(WorldMapComponent.family);
        if (worldMapEntities.size() > 1)
            log.error("More than 1 world map entity found");

        for (Entity entity : worldMapEntities) {
            var worldMapComponent = WorldMapComponent.mapper.get(entity);
            renderMap(worldMapComponent, deltaTime);
        }
    }

    public Entity findEntity(int x, int y, Predicate<Entity> filter) {
        var tile = worldMapComponent.worldMap[x][y];
        if (tile instanceof WorldMapTile.EntityContainer entityContainer)
            return entityContainer.entity() == null ? null : filter.test(entityContainer.entity()) ? entityContainer.entity() : null;

        return null;
        //return findStructure((ent, eng, struct, px, py) -> px == x && py == y);
    }

    public Entity findEntity(int x, int y) {
        var tile = worldMapComponent.worldMap[x][y];
        if (tile instanceof WorldMapTile.EntityContainer entityContainer)
            return entityContainer.entity();

        return null;
        //return findStructure((ent, eng, struct, px, py) -> px == x && py == y);
    }

    public Set<Entity> findStructuresAround(int x, int y, int radius, boolean findFirst, Predicate<Entity> filter) {
        var entities = new HashSet<Entity>();

        // Оптимизация: заранее обрезаем рамки поиска, чтобы не выходить за границы карты,
        // это избавит нас от проверок x >= 0 && x < WORLD_WIDTH внутри цикла
        int startX = Math.max(0, x - radius);
        int endX = Math.min(GameConstants.WORLD_WIDTH - 1, x + radius);
        int startY = Math.max(0, y - radius);
        int endY = Math.min(GameConstants.WORLD_HEIGHT - 1, y + radius);

        for (int checkX = startX; checkX <= endX; checkX++) {
            for (int checkY = startY; checkY <= endY; checkY++) {
                if (checkX == x && checkY == y)
                    continue;

                var tile = worldMapComponent.worldMap[checkX][checkY];
                if (!(tile instanceof WorldMapTile.EntityContainer container))
                    continue;


                var entity = container.entity();
                if (entity == null)
                    continue;

                if (!filter.test(entity))
                    continue;

                entities.add(entity);
                if (findFirst)
                    return entities;
            }
        }

        return entities;
    }


    public void removeStructure(int x, int y) {
        var tile = worldMapComponent.worldMap[x][y];
        if (tile instanceof WorldMapTile.EntityContainer container) {
            var ent = container.entity();
            if (ent == null)
                return;

            getEngine().removeEntity(ent);
            return;
        }

        iterateStructures((e, eng, struct, px, py) -> {
            if (px == x && py == y) {
                eng.removeEntity(e);
                return StructureHandlerResult.BREAK;
            }
            return StructureHandlerResult.CONTINUE;
        });
    }

    public void iterateStructures(StructureHandler handler) {
        var engine = getEngine();
        var entities = engine.getEntitiesFor(structTileFamily);

        for (Entity entity : entities) {
            var position = PositionComponent.mapper.get(entity);
            var structComp = StructureComponent.mapper.get(entity);
            try {
                var result = handler.handleStructure(entity, engine, structComp, position.tilePosX(),
                        position.tilePosY());
                if (result == StructureHandlerResult.CONTINUE)
                    continue;
                else if (result == StructureHandlerResult.BREAK)
                    break;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public Entity findStructure(StructureFinder finder) {
        var engine = getEngine();
        var entities = engine.getEntitiesFor(structTileFamily);

        for (Entity entity : entities) {
            var posComp = PositionComponent.mapper.get(entity);
            var structComp = StructureComponent.mapper.get(entity);
            try {
                if (finder.check(entity, engine, structComp, posComp.tilePosX(), posComp.tilePosY()))
                    return entity;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return null;
    }

    private void addRemoveEntity(Entity entity, boolean remove) {
        if (!StructureComponent.mapper.has(entity))
            return;


        var posComp = PositionComponent.mapper.get(entity);
        if (posComp == null || posComp.positionType != PositionType.STATIC)
            return;


        for (Vector2i position : posComp.positions()) {
            var tilePosX = position.x();
            var tilePosY = position.y();

            var tile = worldMapComponent.worldMap[tilePosX][tilePosY];
            if (tile instanceof WorldMapTile.EntityContainerControl entityContainer) {
                entityContainer.set(remove ? null : entity);
            } else
                log.warn("Tile on {} {} is not entity container", tilePosX, tilePosY);
        }

    }

    @Override
    public void entityAdded(Entity entity) {
        addRemoveEntity(entity, false);
    }

    @Override
    public void entityRemoved(Entity entity) {
        addRemoveEntity(entity, true);
    }
}