package com.mixfa.freq_wars.internal.logic.core.impl;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.mixfa.freq_wars.api.model.GameConstants;
import com.mixfa.freq_wars.api.model.WorkloadProvider;
import com.mixfa.freq_wars.internal.logic.core.Flags;
import com.mixfa.freq_wars.internal.logic.core.LogicIteratingSystem;
import com.mixfa.freq_wars.internal.logic.resource.component.ResourceProcessorComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import org.apache.commons.collections4.queue.CircularFifoQueue;

import java.util.HashMap;
import java.util.Map;


public class WorkloadProviderImpl extends LogicIteratingSystem implements WorkloadProvider {

    @AllArgsConstructor
    @NoArgsConstructor
    private static final class MutableInt {
        public int value = 0;
    }

    // Фиксируем максимальный размер истории (например, 10 секунд)
    private static final int HISTORY_SIZE = 10;

    private final Map<Integer,CircularFifoQueue<MutableInt>> structMap = new HashMap<>(HISTORY_SIZE);
    private int tickCounter = 0;

    public WorkloadProviderImpl() {
        super(Family.all(ResourceProcessorComponent.class, StructureComponent.class).get());
    }

    @Override
    public float loadOf(int structId) {
        var queue = structMap.get(structId);
        if (queue == null || queue.isEmpty()) return 0.0f;

        // Берём зафиксированный предыдущий тик
        int lastTicks = queue.peek().value;
        return lastTicks <= 0 ? 0.0f : (float) lastTicks / GameConstants.TICKS_PER_SECOND;
    }

    @Override
    public float[] historyOf(int structId) {
        var queue = structMap.get(structId);
        if (queue == null || queue.isEmpty()) return new float[0];

        var history = new float[queue.size()];
        int i = 0;
        for (var item : queue) {
            history[i++] = item.value <= 0 ? 0.0f : (float) item.value / GameConstants.TICKS_PER_SECOND;
        }
        return history;
    }

    @Override
    public void processLogic(float deltaTime) {
        ++tickCounter;

        // Сдвигаем интервал каждый 1 сек (GameConstants.TICKS_PER_SECOND)
        if (tickCounter >= GameConstants.TICKS_PER_SECOND) {
            tickCounter = 0;
            for (var entry : structMap.entrySet()) {
                entry.getValue().add(new MutableInt(0));
            }
        }

        super.processLogic(deltaTime);
    }

    @Override
    protected void processEntity(Entity entity, float deltaTime) {
        var id = Flags.extractId(entity.flags);

        var processorCmp = ResourceProcessorComponent.mapper.get(entity);
        if (!processorCmp.timer.isActive()) return;

        var queue = structMap.computeIfAbsent(id, k -> {
            var q = new CircularFifoQueue<MutableInt>(HISTORY_SIZE);
            q.add(new MutableInt(0)); // Начальный элемент для безопасной работы
            return q;
        });

        // Увеличиваем счетчик активных тиков в текущем окне
        queue.get(queue.size() - 1).value++;
    }

    // Вызывать при уничтожении структуры
    public void onStructureRemoved(int structId) {
        structMap.remove(structId);
    }
}