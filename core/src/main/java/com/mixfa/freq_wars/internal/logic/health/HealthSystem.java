package com.mixfa.freq_wars.internal.logic.health;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.core.LogicIteratingSystem;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.resouceConsuming.component.ResourceConsumerComponent;
import com.mixfa.freq_wars.internal.logic.structure.MapSystem;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.utils.Utils;
import com.mixfa.freq_wars.internal.logic.health.component.*;

public class HealthSystem extends LogicIteratingSystem {
    private static final Family healerStructFamily = Family.all(HealthComponent.class, ResourceConsumerComponent.class, HealingComponent.class, PositionComponent.class, StructureComponent.class).get();
    private final MapSystem mapSystem;

    public HealthSystem(MapSystem mapSystem) {
        super(healerStructFamily, 6);
        this.mapSystem = mapSystem;
    }

    public static boolean isHealable(Entity ent) {
        return HealthComponent.mapper.has(ent);
    }

    @Override
    protected void processEntity(Entity entity, float deltaTime) {
        var isEnemy = Flags.isEnemy(entity);
        var healingCmp = HealingComponent.mapper.get(entity);
        var posCmp = PositionComponent.mapper.get(entity);
        var healthCmp = HealthComponent.mapper.get(entity);
        var resourceConsumerCmp = ResourceConsumerComponent.mapper.get(entity);

        if (!healthCmp.isWorking() || !resourceConsumerCmp.tryConsumeResources())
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