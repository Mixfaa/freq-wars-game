package com.mixfa.freq_wars.internal.logic.system;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.EntitySystem;
import com.badlogic.ashley.core.Family;
import com.mixfa.freq_wars.api.model.Structure;
import com.mixfa.freq_wars.internal.logic.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.component.TileComponent;
import com.mixfa.freq_wars.internal.utils.StructureFinder;
import com.mixfa.freq_wars.internal.utils.StructureHandler;
import com.mixfa.freq_wars.internal.utils.StructureHandlerResult;

import java.util.ArrayList;
import java.util.List;

public class StructureSystem extends EntitySystem {
    private static final Family structTileFamily = Family.all(StructureComponent.class, TileComponent.class).get();

    public StructureComponent createComponent(Structure structure) {
        return new StructureComponent(structure);
    }

    public List<Entity> findEntities(Structure structure) {

        var entities = new ArrayList<Entity>();
        iterateStructures((ent, eng, struct, px, py) -> {
            if (struct == structure)
                entities.add(ent);

            return StructureHandlerResult.CONTINUE;
        });

        return entities;
    }

    public List<Entity> findEntities(int x, int y) {
        var entities = new ArrayList<Entity>();
        iterateStructures((ent, eng, struct, px, py) -> {
            if (px == x && py == y)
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

    public boolean containsStructure(int x, int y) {
        return findEntity(x, y) != null;
    }

    public Entity findEntity(int x, int y) {
        return findStructure((ent, eng, struct, px, py) -> px == x && py == y);
    }

    public Entity findEntity(Structure structure) {
        return findStructure((ent, eng, struct, px, py) -> struct == structure);
    }

    public void removeStructure(int x, int y) {
        iterateStructures((e, eng, struct, px, py) ->
        {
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
            var tile = TileComponent.mapper.get(entity);
            var struct = StructureComponent.mapper.get(entity).structure;
            try {
                var result = handler.handleStructure(entity, engine, struct, tile.x, tile.y);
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
            var tile = TileComponent.mapper.get(entity);
            var struct = StructureComponent.mapper.get(entity).structure;
            try {
                if (finder.check(entity, engine, struct, tile.x, tile.y))
                    return entity;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return null;
    }
}
