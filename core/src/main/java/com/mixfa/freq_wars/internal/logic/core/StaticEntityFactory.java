package com.mixfa.freq_wars.internal.logic.core;

import com.badlogic.ashley.core.Entity;
import lombok.Getter;
import lombok.experimental.Accessors;

import java.util.function.Consumer;

@Accessors(fluent = true)
public final class StaticEntityFactory extends EntityFactory {
    @Getter
    private static final StaticEntityFactory instance = new StaticEntityFactory();

    public static EntityFactory modified(Consumer<Entity> modifier) {
        return new EntityFactory() {
            @Override
            Entity createEntity(int flags) {
                var ent = StaticEntityFactory.instance.createEntity(flags);
                modifier.accept(ent);
                return ent;
            }
        };
    }

    public Entity createEntity(int entityFlags) {
        var ent = new Entity();
        ent.flags = Flags.setId(entityFlags, SeqIdGenerator.entityIdGenerator().nextId());
        return ent;
    }

    public Entity createPlayerStructure() {
        return createEntity(Flags.PLAYER_ENTITY | Flags.SERIALIZABLE);
    }

    public Entity createPlayerEntity(int flags) {
        return createEntity(Flags.setFlag(flags, Flags.PLAYER_ENTITY));
    }

    public Entity createEnemyEntity() {
        return createEntity(Flags.ENEMY_ENTITY);
    }
}