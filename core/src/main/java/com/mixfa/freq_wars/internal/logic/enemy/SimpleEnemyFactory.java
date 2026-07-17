package com.mixfa.freq_wars.internal.logic.enemy;


import java.util.HashMap;
import java.util.Map;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.model.EnemyType;
import com.mixfa.freq_wars.api.model.Timer;
import com.mixfa.freq_wars.internal.logic.core.EntityFactory;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.core.function.DamageFunction;
import com.mixfa.freq_wars.internal.logic.core.function.FrequencyFunction;
import com.mixfa.freq_wars.internal.logic.damage.component.DamageComponent;
import com.mixfa.freq_wars.internal.logic.enemy.component.EnemyComponent;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.moving.component.MovableComponent;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.rendering.AtlasManagerSystem;
import com.mixfa.freq_wars.internal.utils.Utils;

public class SimpleEnemyFactory implements EnemyFactory {
    private final DamageFunction linearDamageFunction = (maxDamage, maxRadius, distanceToEntity) -> {
        if (distanceToEntity >= maxRadius || distanceToEntity <= 0f)
            return 0f;

        return maxDamage * (1.0f - (distanceToEntity / maxRadius));
    };

    private static FrequencyFunction makeDamageFreqFunc(float speed, float min, float max) {
        return (x) -> (float) Math.sin(x * speed);
    }


    private static FrequencyFunction makeHealthFreqFunc(float freq) {
        return (_) -> freq;
    }

    private record ComponentPrototypes(
            MovableComponent movableComponent,
            HealthComponent healthComponent,
            DamageComponent damageComponent
    ) {
    }

    private final Map<EnemyType, ComponentPrototypes> componentPrototypes = new HashMap<>() {{
        for (EnemyType type : EnemyType.values())
            put(type, new ComponentPrototypes(
                    createMovable(type),
                    createHealth(type),
                    createDamaging(type)
            ));
    }};

    private MovableComponent createMovable(EnemyType type) {
        return switch (type) {
            case DRONE_1, DRONE_2, DRONE_3 -> new MovableComponent(32 * 3f, true);
            case FOOD_BOT -> new MovableComponent(32 * 1.7f, false);
            case ROBOT -> new MovableComponent(32 * 1.3f, false);
        };
    }

    private HealthComponent createHealth(EnemyType type) {
        return switch (type) {
            case DRONE_1 -> new HealthComponent(100f, 100f, makeHealthFreqFunc(0.4f));
            case DRONE_2 -> new HealthComponent(100f, 100f, makeHealthFreqFunc(0.6f));
            case DRONE_3 -> new HealthComponent(100f, 100f, makeHealthFreqFunc(0.8f));
            case FOOD_BOT -> new HealthComponent(500f, 500f, makeHealthFreqFunc(0.25f));
            case ROBOT -> new HealthComponent(500f, 500f, makeHealthFreqFunc(0.65f));
        };
    }

    private DamageComponent createDamaging(EnemyType type) {
        return switch (type) {
            case DRONE_1 -> new DamageComponent(
                    100,
                    3 * 32,
                    linearDamageFunction,
                    makeDamageFreqFunc(3, 0, 0.333333f)
            );
            case DRONE_2 -> new DamageComponent(
                    100,
                    3 * 32,
                    linearDamageFunction,
                    makeDamageFreqFunc(3, 0.333333f, 0.666666f)
            );
            case DRONE_3 -> new DamageComponent(
                    100,
                    3 * 32,
                    linearDamageFunction,
                    makeDamageFreqFunc(3, 0.666666f, 1)
            );
            case FOOD_BOT -> new DamageComponent(
                    500,
                    3 * 32,
                    linearDamageFunction,
                    makeDamageFreqFunc(3, 0, 0.5f)
            );
            case ROBOT -> new DamageComponent(
                    500,
                    3 * 32,
                    linearDamageFunction,
                    makeDamageFreqFunc(3, 0.5f, 1)
            );
        };
    }

    @Override
    public Entity createEnemyEntity(EnemyType type, float posX, float posY, AtlasManagerSystem atlasManagerSystem) {
        var ent = EntityFactory.createEnemyEntity();
        ent.add(PositionComponent.entity(posX, posY));
        ent.add(atlasManagerSystem.getComponentFor(Utils.getEnemyTexture(type)));
        ent.add(new EnemyComponent(
                type,
                Utils.getEnemyDefaultLogic(type),
                Timer.defaultDurationTimer()
        ));

        var prototypes = componentPrototypes.get(type);

        ent.add(prototypes.damageComponent.copy());
        ent.add(prototypes.healthComponent.copy());
        ent.add(prototypes.movableComponent.copy());

        return ent;
    }
}
