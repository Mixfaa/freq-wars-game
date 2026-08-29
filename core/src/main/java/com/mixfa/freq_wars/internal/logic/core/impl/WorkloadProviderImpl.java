package com.mixfa.freq_wars.internal.logic.core.impl;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.EntityListener;
import com.badlogic.ashley.core.Family;
import com.mixfa.freq_wars.api.model.GameConstants;
import com.mixfa.freq_wars.api.model.WorkloadProvider;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.core.LogicIteratingSystem;
import com.mixfa.freq_wars.internal.logic.resource.component.ResourceProcessorComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import org.apache.commons.collections4.queue.CircularFifoQueue;

import java.util.HashMap;
import java.util.Map;


public class WorkloadProviderImpl extends LogicIteratingSystem implements WorkloadProvider, EntityListener {
    private static final class MutableInt {
        public int value;

        public MutableInt(int value) {
            this.value = value;
        }
    }

    private static final int HISTORY_SIZE = 10;

    private final Map<Integer, CircularFifoQueue<MutableInt>> structMap = new HashMap<>();
    private int tickCounter = 0;

    private static final Family family = Family.all(StructureComponent.class, ResourceProcessorComponent.class).get();

    public WorkloadProviderImpl() {
        super(family, 1000);
    }

    @Override
    public void addedToEngine(Engine engine) {
        engine.addEntityListener(family, this);
        super.addedToEngine(engine);
    }

    @Override
    public float loadOf(int structId) {
        var queue = structMap.get(structId);
        if (queue == null || queue.size() < 2) return 0.0f;

        int currentTicks = queue.get(queue.size() - 2).value;
        return (float) Math.min(currentTicks, GameConstants.TICKS_PER_SECOND) / GameConstants.TICKS_PER_SECOND;
    }


    @Override
    public void historyOf(int structId, float[] history) {
        var queue = structMap.get(structId);
        if (queue == null || queue.size() < 2) return;


        int historyIndex = 0;
        int queueIndex = 0;

        while (historyIndex < history.length) {
            var value = queue.get(queueIndex).value;
            history[historyIndex] = value <= 0 ? 0.0f : (float) value / GameConstants.TICKS_PER_SECOND;

            ++historyIndex;
            var nextQueueIndex = queueIndex + 1;
            if (nextQueueIndex != queue.size() - 1)
                queueIndex = nextQueueIndex;
        }
    }

    @Override
    public void processLogic(float deltaTime) {
        ++tickCounter;

        // Сдвиг интервала каждую 1 секунду
        if (tickCounter >= GameConstants.TICKS_PER_SECOND) {
            tickCounter = 0;

            for (var queue : structMap.values()) {
                if (queue.isFull()) {
                    MutableInt recycled = queue.remove();
                    recycled.value = 0;
                    queue.add(recycled);
                } else {
                    queue.add(new MutableInt(0));
                }
            }
        }
    }

    @Override
    public void processEntityLogic(Entity entity, float deltaTime) {
        var id = Flags.extractId(entity.flags);

        var processorCmp = ResourceProcessorComponent.mapper.get(entity);
        if (!processorCmp.timer.isActive()) return;

        var queue = structMap.computeIfAbsent(id, k -> {
            var q = new CircularFifoQueue<MutableInt>(HISTORY_SIZE);
            q.add(new MutableInt(0));
            return q;
        });

        // Инкрементируем счетчик тиков в текущем окне (хвост)
        queue.get(queue.size() - 1).value++;
    }

    @Override
    public void entityAdded(Entity entity) {

    }

    @Override
    public void entityRemoved(Entity entity) {
        var struct = StructureComponent.mapper.get(entity);
        structMap.remove(struct.structControl.id());
    }
}