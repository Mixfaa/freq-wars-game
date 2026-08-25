package com.mixfa.freq_wars.api.model.logic;

import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.control.NetworkPacket;
import com.mixfa.freq_wars.api.model.nsdata.NetworkStructData;

import java.util.function.BiConsumer;
import java.util.function.BiFunction;

public interface Terminators {
    interface BiFunctionToConsumer<T extends NetworkPacket, Out extends NetworkPacket> extends BiConsumer<T, Context>, BiFunction<T, Context, Out> {
        @Override
        default void accept(T t, Context context) {
            var result = apply(t, context);
            if (result != null)
                context.sink().accept(result);
        }
    }

    class CircleSender implements BiFunctionToConsumer<ResourceToken, ResourceToken> {
        private int index = 0;

        @Override
        public ResourceToken apply(ResourceToken token, Context context) {
            var selectedPorts = context.control().findFistDataOfClass(NetworkStructData.ConnectionSelectData.class);

            var structControl = context.control();
            var ports = structControl.ports();

            int size = ports.size();
            if (size == 0) {
                // Если нет подключенных портов, отправляем токен в дефолтный sink (например, в инвентарь или сброс)
                return token;
            }

            index = index % size;
            var targetPort = ports.get(index);
            if (selectedPorts != null && selectedPorts.isEnabled(targetPort)) {
                index = (index + 1) % size;
                structControl.send(targetPort, token, 0);
            }

            return null;
        }
    }

    class BalancingSender implements BiFunctionToConsumer<ResourceToken, ResourceToken> {
        public static final BalancingSender instance = new BalancingSender();

        private BalancingSender() {
        }

        @Override
        public ResourceToken apply(ResourceToken token, Context context) {
            var structControl = context.control();
            var ports = structControl.ports();

            var balancingData = structControl.findFistDataOfClass(NetworkStructData.BalancingData.class);
            if (balancingData == null) {
                return token;

            }
            var table = balancingData.getTable();

            var balancing = table.get(token.resourceType());
            if (balancing == null) {
                return token;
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

            return null;
        }
    }

    class PutToStorage implements BiFunctionToConsumer<ResourceToken,ResourceToken> {
        public static final PutToStorage instance = new PutToStorage();


        @Override
        public ResourceToken apply(ResourceToken token, Context context) {
            context.control().putToken(token);
            return null;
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