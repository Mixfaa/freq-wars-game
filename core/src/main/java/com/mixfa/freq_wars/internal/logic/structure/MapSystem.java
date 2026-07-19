package com.mixfa.freq_wars.internal.logic.structure;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.EntityListener;
import com.badlogic.ashley.core.EntitySystem;
import com.badlogic.ashley.core.Family;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.mixfa.freq_wars.api.model.GameException;
import com.mixfa.freq_wars.api.model.Structure;
import com.mixfa.freq_wars.internal.logic.core.GameConstants;
import com.mixfa.freq_wars.internal.logic.core.function.StructureFinder;
import com.mixfa.freq_wars.internal.logic.core.function.StructureHandler;
import com.mixfa.freq_wars.internal.logic.core.function.StructureHandlerResult;
import com.mixfa.freq_wars.internal.logic.position.PositionType;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.WorldMapComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.WorldMapTile;
import com.mixfa.freq_wars.internal.utils.Utils;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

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
        WorldGenerator.generateWorld(this);
    }

    public void checkTileForDeployment(int x, int y) {
        Utils.checkPos(x, y);
        if (!worldMapComponent.worldMap[x][y].canPlaceStructure())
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

    public List<Entity> findEntities(Structure structure) {
        var entities = new ArrayList<Entity>();
        iterateStructures((ent, eng, structComp, px, py) -> {
            if (structComp.structure == structure)
                entities.add(ent);

            return StructureHandlerResult.CONTINUE;
        });

        return entities;
    }

    public <T extends Structure> void removeStructure(T structure) {
        var engine = getEngine();
        var entites = findEntities(structure);
        entites.forEach(engine::removeEntity);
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

        for (int[] dir : Utils.ALL_DIRECTIONS) {

            for (int i = 1; i <= radius; i++) {
                int checkX = x + (i * dir[0]);
                int checkY = y + (i * dir[1]);

                if (checkX >= 0 && checkX < GameConstants.WORLD_WIDTH && checkY >= 0
                        && checkY < GameConstants.WORLD_HEIGHT) {
                    var tile = worldMapComponent.worldMap[checkX][checkY];
                    if (!(tile instanceof WorldMapTile.EntityContainer container))
                        continue;

                    var entity = container.entity();
                    if (entity == null)
                        continue;

                    if (filter.test(entity))
                        entities.add(entity);

                    if (findFirst)
                        return entities;
                }
            }
        }

        return entities;
    }

    public Entity findEntity(Structure structure) {
        return findStructure((ent, eng, struct, px, py) -> struct.structure == structure);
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
                switch (result) {
                case CONTINUE:
                    continue;
                case BREAK:
                    break;
                }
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

        var tilePosX = posComp.tilePosX();
        var tilePosY = posComp.tilePosY();

        var tile = worldMapComponent.worldMap[tilePosX][tilePosY];
        if (!(tile instanceof WorldMapTile.EntityContainerControl entityContainer))
            return;

        entityContainer.set(remove ? null : entity);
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