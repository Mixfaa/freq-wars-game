package com.mixfa.freq_wars.api.model.nsdata;

import com.mixfa.freq_wars.api.model.ResourceType;
import com.mixfa.freq_wars.api.model.control.NetworkStructure;
import lombok.*;

import java.util.*;
import java.util.function.Function;

public sealed interface NetworkStructData {
    String name();

    void setName(String name);

    @RequiredArgsConstructor
    enum DataType {
        NUMBER(NumberData::new),
        OBJECT(ObjectData::new),
        BOOLEAN(BooleanData::new),
        ENUM(EnumData::new),
        LIST(ListData::new),
        STRING(StringData::new),
        CONNECTIONS(ConnectionSelectData::new);

        public final Function<String, NetworkStructData> creator;
    }

    @Setter
    @AllArgsConstructor
    @ToString
    non-sealed abstract class NetworkStructDataImpl implements NetworkStructData {
        private String name;

        @Override
        public String name() {
            return name;
        }
    }

    @Getter
    @Setter
    @ToString
    non-sealed class NumberData extends NetworkStructDataImpl implements NetworkStructData {
        private Number value = 0;

        public NumberData(String name) {
            super(name);
        }
    }

    @Getter
    @Setter
    @ToString
    non-sealed class ObjectData extends NetworkStructDataImpl implements NetworkStructData {
        private Object value;

        public ObjectData(String name) {
            super(name);
        }
    }

    @Getter
    @Setter
    @ToString
    non-sealed class BooleanData extends NetworkStructDataImpl implements NetworkStructData {
        private boolean value;

        public BooleanData(String name) {
            super(name);
        }
    }

    @Getter
    @ToString
    non-sealed class ListData extends NetworkStructDataImpl implements NetworkStructData {
        private final List<NetworkStructData> value = new ArrayList<>();

        public ListData(String name) {
            super(name);
        }
    }

    @Getter
    @Setter
    @ToString
    non-sealed class EnumData extends NetworkStructDataImpl implements NetworkStructData {
        private Object value;
        private Object[] values;

        public EnumData(String name) {
            super(name);
        }
    }

    @Getter
    @Setter
    @ToString
    non-sealed class StringData extends NetworkStructDataImpl implements NetworkStructData {
        private String value;

        public StringData(String name) {
            super(name);
        }
    }

    @Getter
    @Setter
    @ToString
    non-sealed class ResourceConsumerData extends NetworkStructDataImpl implements NetworkStructData {
        private Set<ResourceType> resourceTypes;

        public ResourceConsumerData(String name, Set<ResourceType> resourceTypes) {
            super(name);
            this.resourceTypes = resourceTypes;
        }
    }

    @Getter
    @ToString
    non-sealed class ConnectionSelectData extends NetworkStructDataImpl implements NetworkStructData {
        @Setter
        private boolean isInverted = true;
        private final Set<NetworkStructure> selectedConnections = Collections.newSetFromMap(new WeakHashMap<>());

        public boolean isDisabled(NetworkStructure structure) {
            return !isEnabled(structure);
        }

        public boolean isEnabled(NetworkStructure structure) {
            return isInverted != selectedConnections.contains(structure);
        }

        public ConnectionSelectData(String name) {
            super(name);
        }
    }
}