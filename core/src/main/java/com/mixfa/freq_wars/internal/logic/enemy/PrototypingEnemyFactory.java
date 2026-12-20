package com.mixfa.freq_wars.internal.logic.enemy;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.api.core.GameConstants;
import com.mixfa.freq_wars.api.enumeration.EnemyType;
import com.mixfa.freq_wars.internal.logic.core.EntityFactory;
import com.mixfa.freq_wars.internal.logic.core.function.DamageScaleFunction;
import com.mixfa.freq_wars.internal.logic.core.function.EntityDamagePredicate;
import com.mixfa.freq_wars.internal.logic.damage.component.DamageComponent;
import com.mixfa.freq_wars.internal.logic.enemy.component.EnemyComponent;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.moving.component.MovableComponent;
import com.mixfa.freq_wars.internal.logic.moving.component.VelocityComponent;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.rendering.AtlasManagerSystem;
import com.mixfa.freq_wars.internal.utils.Utils;

import java.util.HashMap;
import java.util.Map;

public class PrototypingEnemyFactory implements EnemyFactory {
    private final EntityFactory entities;
    private final DefaultEnemyLogic defaultLogic = new DefaultEnemyLogic();

    public PrototypingEnemyFactory(EntityFactory entities) {
        this.entities = entities;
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
            case DRONE_1, DRONE_2, DRONE_3 -> new MovableComponent(GameConstants.TILE_HEIGHT * 3f, true);
            case FOOD_BOT -> new MovableComponent(GameConstants.TILE_HEIGHT * 1.7f, false);
            case ROBOT -> new MovableComponent(GameConstants.TILE_HEIGHT * 1.3f, false);
        };
    }

    private HealthComponent createHealth(EnemyType type) {
        return switch (type) {
            case DRONE_1, DRONE_2, DRONE_3 -> new HealthComponent(100f, 100f);
            case FOOD_BOT, ROBOT -> new HealthComponent(500f, 500f);
        };
    }

    private DamageComponent createDamaging(EnemyType type) {
        return switch (type) {
            case DRONE_1, DRONE_2, DRONE_3 -> new DamageComponent(
                    250,
                    3 * GameConstants.TILE_HEIGHT,
                    DamageScaleFunction.LinearDamageScaleFunction.getInstance(),
                    EntityDamagePredicate.SimpleRadiusDamagePredicate.instance
            );
            case FOOD_BOT, ROBOT -> new DamageComponent(
                    500,
                    3 * GameConstants.TILE_HEIGHT,
                    DamageScaleFunction.LinearDamageScaleFunction.getInstance(),
                    EntityDamagePredicate.SimpleRadiusDamagePredicate.instance
            );
        };
    }

    @Override
    public Entity createEnemyEntity(EnemyType type, float posX, float posY, AtlasManagerSystem atlasManagerSystem) {
        var ent = entities.createEnemyEntity();
        ent.add(PositionComponent.entity(posX, posY));
        ent.add(atlasManagerSystem.getComponentFor(Utils.getEnemyTexture(type)));
        ent.add(new EnemyComponent(type, defaultLogic));
        ent.add(new VelocityComponent());

        var prototypes = componentPrototypes.get(type);

        ent.add(prototypes.damageComponent.copy());
        ent.add(prototypes.healthComponent.copy());
        ent.add(prototypes.movableComponent.copy());

        return ent;
    }
}