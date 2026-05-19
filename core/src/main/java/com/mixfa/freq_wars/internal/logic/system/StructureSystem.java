package com.mixfa.freq_wars.internal.logic.system;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.EntitySystem;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.utils.ImmutableArray;
import com.mixfa.freq_wars.api.model.Structure;
import com.mixfa.freq_wars.internal.logic.component.StructureComponent;

import java.util.ArrayList;
import java.util.List;

public class StructureSystem extends EntitySystem {
    private static final Family family = Family.all(StructureComponent.class).get();


    private static void populateList(
            Structure structure,
            List<Entity> foundEntities,
            ImmutableArray<Entity> entities,
            int offset
    ) {
        for (int i = offset; i < entities.size(); i++) {
            var entity = entities.get(i);

            var structureComp = StructureComponent.mapper.get(entity);
            if (structureComp.structure == structure)
                foundEntities.add(entity);
        }
    }

    public StructureComponent createComponent(Structure structure) {
        return new StructureComponent(structure);
    }

    public List<Entity> findEntitiesForStructure(Structure structure) {
        var engine = getEngine();

        List<Entity> foundEntities = null;
        var entities = engine.getEntitiesFor(family);

        for (int i = 0; i < entities.size(); i++) {
            var entity = entities.get(i);

            var structureComp = StructureComponent.mapper.get(entity);
            if (structureComp.structure == structure) {
                foundEntities = new ArrayList<>(2);
                foundEntities.add(entity);

                populateList(structure, foundEntities, entities, i + 1);
                break;
            }
        }

        return foundEntities == null ? List.of() : foundEntities;
    }
}
