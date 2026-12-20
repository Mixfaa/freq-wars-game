package com.mixfa.freq_wars.internal.logic.task;

import com.badlogic.ashley.core.Family;
import com.mixfa.freq_wars.api.*;
import com.mixfa.freq_wars.api.core.Structure;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.api.enumeration.StructureType;
import com.mixfa.freq_wars.api.model.NetworkPacket;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.network.PacketHandler;
import com.mixfa.freq_wars.api.network.PacketReceivedResult;
import com.mixfa.freq_wars.api.network.StructureControl;
import com.mixfa.freq_wars.api.nsdata.NetworkStructData;
import com.mixfa.freq_wars.internal.logic.core.EntityFactory;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.core.LogicEntitySystem;
import com.mixfa.freq_wars.internal.logic.group.NameGenerator;
import com.mixfa.freq_wars.internal.logic.inventory.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.inventory.StructureSystem;
import com.mixfa.freq_wars.internal.logic.position.PositionType;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.rendering.AtlasManagerSystem;
import com.mixfa.freq_wars.internal.logic.structure.MapSystem;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.task.component.TaskComponent;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkModel;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class TaskSystem extends LogicEntitySystem {
    private final Random random = new Random();
    private final AtlasManagerSystem atlasManagerSystem;
    private final MapSystem mapSystem;
    private static final Family family = Family.all(TaskComponent.class, StructureComponent.class).get();

    private final EntityFactory entities;
    private final NameGenerator names;

    public TaskSystem(EntityFactory entities, NameGenerator names, AtlasManagerSystem atlasManagerSystem, MapSystem mapSystem) {
        this.atlasManagerSystem = atlasManagerSystem;
        this.mapSystem = mapSystem;
        this.entities = entities;
        this.names = names;
    }

    private static final class TaskImpl implements Structure, PacketHandler {

        public TaskImpl(StructureControl control) {
            control.addPacketHandler(this);
        }

        @Override
        public PacketReceivedResult onPacketReceived(StructureControl structureControl, NetworkPacket packet, StructureControl source, long flags) {
            if (packet instanceof ResourceToken token && structureControl instanceof StructureControlImpl impl) {
                TaskComponent.mapper.get(impl.entity).progress.merge(
                        token.resourceType(),
                        token.amount(),
                        Long::sum
                );
                token.consume();
            }
            return PacketReceivedResult.PROCESSED;
        }
    }

    public void createRandomTask(int x, int y) {
        if (getEngine().getEntitiesFor(family).size() >= 5)
            throw new GameException("Tasks limit reached");

        var target = new HashMap<ResourceType, Long>();

        for (int i = 0; i < random.nextInt(1, 3); i++) {
            var resource = ResourceType.forTasks[random.nextInt(ResourceType.forTasks.length)];
            var amount = random.nextInt(1, 5) * 1_000_000L;

            target.put(resource, amount);
        }

        mapSystem.checkTileForDeployment(x, y);

        createTask(
                x, y,
                target
        );
    }

    private void createTask(int x, int y, Map<ResourceType, Long> target) {
        var ent = entities.createPlayerEntity(Flags.SERIALIZABLE);
        ent.add(PositionComponent.tile(x, y, PositionType.STATIC));
        ent.add(names.fakeTaskName());
        ent.add(atlasManagerSystem.getComponentFor(AtlasManagerSystem.Texture.TASK_STORAGE));
        ent.add(new TaskComponent(target));
        var structControl = new StructureControlImpl(ent, getEngine().getSystem(NetworkModel.class), getEngine().getSystem(StructureSystem.class));
        ent.add(new StructureComponent(
                StructureType.TASK_STORAGE,
                structControl,
                new TaskImpl(structControl)
        ));

        structControl.data().add(new NetworkStructData.ResourceData("Task", target.keySet()));

        getEngine().addEntity(ent);
    }
}