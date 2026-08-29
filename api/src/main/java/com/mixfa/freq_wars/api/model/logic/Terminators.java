package com.mixfa.freq_wars.api.model.logic;

import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.control.StructureControl;
import com.mixfa.freq_wars.api.model.nsdata.NetworkStructData;

public interface Terminators {
    class CircleSender implements BiFunctionToConsumer<ResourceToken, ResourceToken> {
        private int index = 0;

        @Override
        public ResourceToken apply(ResourceToken token, Context context) {
            var selectedPorts = context.control().findFirstDataOfClassOr(NetworkStructData.ConnectionSelectData.class, NetworkStructData.ConnectionSelectData.AllEnabled.instance);

            var structControl = context.control();
            var ports = structControl.ports();

            int size = ports.size();
            if (size == 0)
                return token;

            while (index < size) {
                var targetPort = ports.get(index);
                if (selectedPorts.isDisabled(targetPort))
                    continue;

                index = (index + 1) % size;
                structControl.send(targetPort, token, 0);
                return null;
            }

            return token;
        }
    }

    final class FirstPortSender implements BiFunctionToConsumer<ResourceToken, ResourceToken> {
        public static final FirstPortSender instance = new FirstPortSender();

        private FirstPortSender() {
        }

        @Override
        public ResourceToken apply(ResourceToken token, Context context) {
            var ports = context.control().ports();
            var enabledOutputs = context.control().findFirstDataOfClassOr(NetworkStructData.ConnectionSelectData.class, NetworkStructData.ConnectionSelectData.AllEnabled.instance);

            for (StructureControl port : ports) {
                if (enabledOutputs.isDisabled(port)) continue;

                context.control().send(port, token, 0);
                return null;
            }

            return token;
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
            if (balancingData == null)
                return token;

            var table = balancingData.getTable();

            var balancing = table.get(token.resourceType());
            if (balancing == null)
                return token;

            var initialAmount = token.amount();


            for (var cursor : balancing) {
                var key = cursor.key;
                var value = cursor.value;

                if (value < .01f || value > 1.f)
                    continue;

                System.out.println(
                        "Initial: " + initialAmount + "\n" +
                                "Taking: " + initialAmount * value + "\n" +
                                "Value: " + value
                );
                var tokenPart = token.take((long) (initialAmount * value));

                var port = ports.findById(key);
                if (port == null) {
                    token.put(tokenPart);
                    continue;
                }

                structControl.send(port, tokenPart, 0);
            }

            return token;
        }
    }

    class PutToStorage implements BiFunctionToConsumer<ResourceToken, ResourceToken> {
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

    static FirstPortSender firstPortSender() {
        return FirstPortSender.instance;
    }
}