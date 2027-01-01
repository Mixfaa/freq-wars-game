package com.mixfa.freq_wars.internal.logic.health;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.core.LogicIteratingSystem;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.resouceConsuming.component.ResourceConsumerComponent;
import com.mixfa.freq_wars.internal.logic.map.MapSystem;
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
    public void processEntityLogic(Entity entity, float deltaTime) {
        var isEnemy = Flags.isEnemy(entity);
        var healingCmp = HealingComponent.mapper.get(entity);
        var posCmp = PositionComponent.mapper.get(entity);
        var healthCmp = HealthComponent.mapper.get(entity);
        var resourceConsumerCmp = ResourceConsumerComponent.mapper.get(entity);

        if (!healthCmp.isWorking() || !Utils.isControlUnitEnabled(entity))
            return;

        var healableEntities = mapSystem.findStructuresAround(
                posCmp.tilePosX(),
                posCmp.tilePosY(),
                Utils.gameToTilePosX(healingCmp.radius),
                false,
                HealthSystem::isHealable
        );

        boolean consumed = false;
        for (Entity healableEntity : healableEntities) {
            var structIsEnemy = Flags.isEnemy(healableEntity);
            if (isEnemy != structIsEnemy)
                continue;
            var entHealthCmp = HealthComponent.mapper.get(healableEntity);
            if (entHealthCmp.health >= entHealthCmp.maxHealth)
                continue;
            if (!consumed) {
                if (!resourceConsumerCmp.tryConsumeResources())
                    return;
                consumed = true;
            }
            entHealthCmp.receiveHeal(healingCmp.healingPerSec * deltaTime);
        }
    }
}
