package com.mixfa.freq_wars.internal.logic.task;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.mixfa.freq_wars.api.model.*;
import com.mixfa.freq_wars.api.model.control.NetworkPacket;
import com.mixfa.freq_wars.api.model.control.PacketReceivedHandler;
import com.mixfa.freq_wars.api.model.control.PacketReceivedResult;
import com.mixfa.freq_wars.api.model.control.StructureControl;
import com.mixfa.freq_wars.api.model.nsdata.NetworkStructData;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.core.LogicEntitySystem;
import com.mixfa.freq_wars.internal.logic.core.StaticEntityFactory;
import com.mixfa.freq_wars.internal.logic.group.component.NameComponent;
import com.mixfa.freq_wars.internal.logic.inventory.StructureControlImpl;
import com.mixfa.freq_wars.internal.logic.inventory.StructureSystem;
import com.mixfa.freq_wars.internal.logic.position.PositionType;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.rendering.AtlasManagerSystem;
import com.mixfa.freq_wars.internal.logic.structure.MapSystem;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import com.mixfa.freq_wars.internal.logic.task.component.TaskComponent;
import com.mixfa.freq_wars.internal.logic.wire.model.NetworkModel;
import com.mixfa.freq_wars.internal.utils.Utils;

import java.util.HashMap;
import java.util.Map;


public class TaskSystem extends LogicEntitySystem {
    private final AtlasManagerSystem atlasManagerSystem;
    private final MapSystem mapSystem;
    private static final Family family = Family.all(TaskComponent.class, StructureComponent.class).get();
    private boolean flagCheckTasks = false;

    public TaskSystem(AtlasManagerSystem atlasManagerSystem, MapSystem mapSystem) {
        this.atlasManagerSystem = atlasManagerSystem;
        this.mapSystem = mapSystem;
    }

    @Override
    public void processLogic(float deltaTime) {
        if (!flagCheckTasks) return;
        flagCheckTasks = false;
        for (Entity entity : getEngine().getEntitiesFor(family)) {
            var taskCmp = TaskComponent.mapper.get(entity);
            if (taskCmp.isTargetAchieved()) {

            }
        }
    }

    private static final class TaskImpl implements Structure, PacketReceivedHandler {
        private final Entity entity;

        public TaskImpl(StructureControl structureControl, Entity entity) {
            structureControl.subscribeReceive(this);
            this.entity = entity;
        }

        @Override
        public PacketReceivedResult onPacketReceived(StructureControl structureControl, NetworkPacket packet, StructureControl source, long flags) {
            if (packet instanceof ResourceToken token) {
                TaskComponent.mapper.get(entity).progress.merge(
                        token.resourceType(),
                        token.amount(),
                        Long::sum
                );
                token.consume();
            }
            return PacketReceivedResult.PROCESSED;
        }
    }

    public void createRandomTask() {
        if (getEngine().getEntitiesFor(family).size() >= 5)
            throw new GameException("Tasks limit reached");

        var target = new HashMap<ResourceType, Long>();

        for (int i = 0; i < Utils.random.nextInt(1, 3); i++) {
            var resource = ResourceType.forTasks[Utils.random.nextInt(ResourceType.forTasks.length)];
            var amount = Utils.random.nextInt(1, 5) * 1_000_000L;

            target.put(resource, amount);
        }

        int x = Utils.random.nextInt(GameConstants.WORLD_WIDTH);
        int y = Utils.random.nextInt(GameConstants.WORLD_HEIGHT);

        while (!mapSystem.canDeployOnTile(x, y)) {
            x = Utils.random.nextInt(GameConstants.WORLD_WIDTH);
            y = Utils.random.nextInt(GameConstants.WORLD_HEIGHT);
        }

        createTask(
                x, y,
                target
        );
    }

    private void createTask(int x, int y, Map<ResourceType, Long> target) {
        var ent = StaticEntityFactory.instance().createPlayerEntity(Flags.SERIALIZABLE);
        ent.add(PositionComponent.tile(x, y, PositionType.STATIC));
        ent.add(NameComponent.fakeTaskName());
        ent.add(atlasManagerSystem.getComponentFor(AtlasManagerSystem.Texture.TASK_STORAGE));
        ent.add(new TaskComponent(target));
        var structControl = new StructureControlImpl(ent, getEngine().getSystem(NetworkModel.class), getEngine().getSystem(StructureSystem.class));
        ent.add(new StructureComponent(
                StructureType.TASK_STORAGE,
                structControl,
                new TaskImpl(structControl, ent)
        ));

        structControl.data().add(new NetworkStructData.ResourceData("Task", target.keySet()));
        getEngine().addEntity(ent);
    }
}