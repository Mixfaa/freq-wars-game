package com.mixfa.freq_wars.api.model.logic;

import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.nsdata.NetworkStructData;

import java.util.function.BiConsumer;

public interface Terminators {
    class CircleSender implements BiConsumer<ResourceToken, ResourceTokenStream.Context> {
        private int index = 0;

        @Override
        public void accept(ResourceToken token, ResourceTokenStream.Context context) {
            if (token == null) return;
            var selectedPorts = context.structureControl().findFistDataOfClass(NetworkStructData.ConnectionSelectData.class);

            var structControl = context.structureControl();
            var ports = structControl.ports();

            int size = ports.size();
            if (size == 0) {
                // Если нет подключенных портов, отправляем токен в дефолтный sink (например, в инвентарь или сброс)
                context.sink().accept(token);
                return;
            }

            index = index % size;
            var targetPort = ports.get(index);
            if (selectedPorts != null && selectedPorts.isEnabled(targetPort)) {
                index = (index + 1) % size;
                structControl.send(targetPort, token, 0);
            }
        }
    }

    class BalancingSender implements BiConsumer<ResourceToken, ResourceTokenStream.Context> {
        public static final BalancingSender instance = new BalancingSender();

        private BalancingSender() {
        }

        @Override
        public void accept(ResourceToken token, ResourceTokenStream.Context context) {
            var structControl = context.structureControl();
            var ports = structControl.ports();

            var balancingData = structControl.findFistDataOfClass(NetworkStructData.BalancingData.class);
            if (balancingData == null) {
                context.sink().accept(token);
                return;

            }
            var table = balancingData.getTable();

            var balancing = table.get(token.resourceType());
            if (balancing == null) {
                context.sink().accept(token);
                return;
            }

            var initialAmount = token.amount();

            for (var cursor : balancing) {
                var key = cursor.key;
                var value = cursor.value;

                if (value < .01f)
                    continue;

                var tokenPart = token.take((long) (initialAmount * value));

                var port = ports.findById(key);
                if (port == null) {
                    structControl.putToken(tokenPart);
                    continue;
                }

                structControl.send(port, tokenPart, 0);
            }

            structControl.putToken(token);
        }
    }

    class PutToStorage implements BiConsumer<ResourceToken, ResourceTokenStream.Context> {
        public static final PutToStorage instance = new PutToStorage();

        @Override
        public void accept(ResourceToken token, ResourceTokenStream.Context context) {
            context.structureControl().putToken(token);
        }
    }

    static CircleSender circleSender() {
        return new CircleSender();
    }

    static PutToStorage putToStorage() {
        return PutToStorage.instance;
    }

    static BalancingSender balancingSender() {
        return BalancingSender.instance;
    }
}