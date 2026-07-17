package com.mixfa.freq_wars.internal.logic.structure;


import com.mixfa.freq_wars.api.model.GameException;
import com.mixfa.freq_wars.api.model.Structure;
import com.mixfa.freq_wars.api.model.StructureCreators;
import com.mixfa.freq_wars.api.model.StructureType;
import com.mixfa.freq_wars.internal.logic.core.EntityFactory;
import com.mixfa.freq_wars.internal.logic.core.LogicEntitySystem;
import com.mixfa.freq_wars.internal.logic.core.StructurePrice;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.inventory.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.inventory.InventorySystem;
import com.mixfa.freq_wars.internal.logic.position.PositionType;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.rendering.AtlasManagerSystem;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class StructureSystem extends LogicEntitySystem {
    private final InventorySystem inventorySystem;
    private final AtlasManagerSystem atlasManagerSystem;
    private final CloudStorageSystem cloudStorageSystem;
    private final MapSystem mapSystem;

    public StructureSystem(InventorySystem inventorySystem, AtlasManagerSystem atlasManagerSystem, CloudStorageSystem cloudStorageSystem, MapSystem mapSystem) {
        this.inventorySystem = inventorySystem;
        this.atlasManagerSystem = atlasManagerSystem;
        this.cloudStorageSystem = cloudStorageSystem;
        this.mapSystem = mapSystem;
    }

    public <T extends Structure> T deployStructure(int x, int y, StructureCreators.SimpleStructure<T> creator) {
        var posStatus = mapSystem.getStatus(x, y);
        if (!posStatus.entityClean() || posStatus.mapTile().isObstacle())
            throw new GameException("Can't deploy structure on non empty position");

        cloudStorageSystem.tryPayFor(StructurePrice.STRUCTURE);

        var ent = EntityFactory.createPlayerEntity();
        var invComp = inventorySystem.createComponent(ent);
        var structure = creator.create(invComp.inventory);

        var structureComp = new StructureComponent(structure, StructureType.OTHER);
        var posComp = PositionComponent.tile(x, y, PositionType.STATIC);
        var textureComp = atlasManagerSystem.getComponentFor(AtlasManagerSystem.Texture.STRUCTURE);

        ent.add(HealthComponent.forStructure());
        ent.add(invComp);
        ent.add(structureComp);
        ent.add(posComp);
        ent.add(textureComp);

        getEngine().addEntity(ent);
        return structure;
    }

}
