package com.mixfa.freq_wars.internal.logic.event;

import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.internal.logic.core.LogicEntitySystem;
import org.apache.commons.collections4.multimap.ArrayListValuedHashMap;


public class EventSystem extends LogicEntitySystem {
    private final ArrayListValuedHashMap<Class<? extends EventSubscriber>, EventSubscriber> subscribers = new ArrayListValuedHashMap<>();

    public void subscribe(EventSubscriber subscriber) {
        Class<?> currentClass = subscriber.getClass();

        // Проходимся по классу и всем его суперклассам (на случай наследования)
        while (currentClass != null && currentClass != Object.class) {

            // Получаем все интерфейсы, которые реализует этот класс
            for (Class<?> iface : currentClass.getInterfaces()) {

                // Проверяем: это интерфейс-наследник EventSubscriber? (например, OnResourceMoved)
                if (EventSubscriber.class.isAssignableFrom(iface) && iface != EventSubscriber.class) {

                    @SuppressWarnings("unchecked")
                    Class<? extends EventSubscriber> eventType = (Class<? extends EventSubscriber>) iface;

                    // Добавляем в нужную корзину
                    subscribers.put(eventType, subscriber);
                }
            }
            currentClass = currentClass.getSuperclass();
        }
    }


    public void fireOnResourceMoved(
            int inventoryFrom,
            int inventoryTo,
            ResourceToken token
    ) {
        subscribers.get(EventSubscriber.OnResourceMoved.class)
                .forEach(subscriber -> ((EventSubscriber.OnResourceMoved) (subscriber)).onResourceMoved(inventoryFrom, inventoryTo, token));
    }
}
