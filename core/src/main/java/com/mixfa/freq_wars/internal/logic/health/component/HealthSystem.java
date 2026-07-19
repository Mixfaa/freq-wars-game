package com.mixfa.freq_wars.internal.logic.health.component;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.mixfa.freq_wars.api.model.ResourceType;
import com.mixfa.freq_wars.api.model.Structure;
import com.mixfa.freq_wars.api.model.StructureCreators;
import com.mixfa.freq_wars.api.model.StructureType;
import com.mixfa.freq_wars.internal.logic.core.EntityFactory;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.core.LogicIteratingSystem;
import com.mixfa.freq_wars.internal.logic.core.StructurePrice;
import com.mixfa.freq_wars.internal.logic.group.component.NameComponent;
import com.mixfa.freq_wars.internal.logic.inventory.CloudStorageSystem;
import com.mixfa.freq_wars.internal.logic.inventory.InventoryImpl;
import com.mixfa.freq_wars.internal.logic.inventory.InventorySystem;
import com.mixfa.freq_wars.internal.logic.position.PositionType;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.radius.RadiusComponent;
import com.mixfa.freq_wars.internal.logic.rendering.AtlasManagerSystem;
import com.mixfa.freq_wars.internal.logic.structure.MapSystem;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.utils.Utils;

public class HealthSystem extends LogicIteratingSystem {
    private static final Family family = Family.all(HealthComponent.class, HealingComponent.class, PositionComponent.class, StructureComponent.class).get();
    private final MapSystem mapSystem;
    private final AtlasManagerSystem atlasManagerSystem;
    private final CloudStorageSystem cloudStorageSystem;
    private final InventorySystem inventorySystem;

    public HealthSystem(MapSystem mapSystem, AtlasManagerSystem atlasManagerSystem, CloudStorageSystem cloudStorageSystem, InventorySystem inventorySystem) {
        super(family, 6);
        this.mapSystem = mapSystem;
        this.cloudStorageSystem = cloudStorageSystem;
        this.atlasManagerSystem = atlasManagerSystem;
        this.inventorySystem = inventorySystem;
    }

    public static boolean isHealable(Entity ent) {
        return HealthComponent.mapper.has(ent);
    }

    public <T extends Structure> T deployHealer(int x, int y, StructureCreators.SimpleStructure<T> structureCreator) {
        Utils.checkPos(x, y);
        mapSystem.getWorldMap()[x][y].checkCanPlaceStructure();

        cloudStorageSystem.tryPayFor(StructurePrice.HEALER);

        var ent = EntityFactory.createPlayerEntity();

        var healingCmp = HealingComponent.defaultHealingComponent();
        ent.add(HealthComponent.forStructure());
        ent.add(PositionComponent.tile(x, y, PositionType.STATIC));
        ent.add(healingCmp);
        ent.add(new RadiusComponent(() -> healingCmp.radius));
        ent.add(NameComponent.fakeHealerName());
        var inventory = new InventoryImpl(ent, inventorySystem);
        var impl = structureCreator.create(inventory);
        var invCmp = inventorySystem.createComponent(ent, impl, inventory, StructureType.DEFENCE);

        ent.add(invCmp);
        ent.add(atlasManagerSystem.getComponentFor(AtlasManagerSystem.Texture.HEALER));


        getEngine().addEntity(ent);

        return impl;
    }

    @Override
    protected void processEntity(Entity entity, float deltaTime) {
        var isEnemy = Flags.isEnemy(entity);
        var healingCmp = HealingComponent.mapper.get(entity);
        var posCmp = PositionComponent.mapper.get(entity);
        var healthCmp = HealthComponent.mapper.get(entity);

        if (!healthCmp.isWorking())
            return;

        if (!inventorySystem.tryTake(ResourceType.EXECUTABLE_CODE, 1, entity))
            return;

        var healableEntities = mapSystem.findStructuresAround(
                posCmp.tilePosX(),
                posCmp.tilePosY(),
                Utils.gameToTilePosX(healingCmp.radius),
                false,
                HealthSystem::isHealable
        );

        for (Entity healableEntity : healableEntities) {
            var structIsEnemy = Flags.isEnemy(healableEntity);
            if (isEnemy != structIsEnemy)
                continue;
            var entHealthCmp = HealthComponent.mapper.get(healableEntity);

            entHealthCmp.health =
                    Math.clamp(
                            entHealthCmp.health + (int) (healingCmp.healingPerSecond * deltaTime),
                            0,
                            entHealthCmp.maxHealth
                    );
        }

    }
}