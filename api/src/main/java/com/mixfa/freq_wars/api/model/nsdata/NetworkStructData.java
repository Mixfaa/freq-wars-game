package com.mixfa.freq_wars.api.model.nsdata;

import com.carrotsearch.hppc.IntFloatHashMap;
import com.carrotsearch.hppc.IntHashSet;
import com.mixfa.freq_wars.api.model.GameCtx;
import com.mixfa.freq_wars.api.model.ResourceToken;
import com.mixfa.freq_wars.api.model.ResourceType;
import com.mixfa.freq_wars.api.model.control.StructureControl;
import lombok.*;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

public interface NetworkStructData {
    String name();

    void setName(String name);

    @RequiredArgsConstructor
    enum DataType {
        NUMBER(NumberData::new),
        BOOLEAN(BooleanData::new),
        LIST(ListData::new),
        RESOURCE(NetworkStructData.ResourceData::new),
        STRING(StringData::new),
        CONNECTIONS(ConnectionSelectData::new),
        BALANCING(BalancingData::new);

        public final Function<String, NetworkStructData> creator;
    }

    @Setter
    @AllArgsConstructor
    @ToString
    abstract class NetworkStructDataImpl implements NetworkStructData {
        private String name;

        @Override
        public String name() {
            return name;
        }
    }

    @Getter
    @Setter
    @ToString
    final class NumberData extends NetworkStructDataImpl implements NetworkStructData {
        private Number value = 0;

        public NumberData(String name) {
            super(name);
        }
    }

    @Getter
    @Setter
    @ToString
    class BooleanData extends NetworkStructDataImpl implements NetworkStructData {
        public boolean value;

        public BooleanData(String name) {
            super(name);
        }

        public BooleanData(String name, boolean value) {
            super(name);
            this.value = value;
        }
    }

    @Getter
    @ToString
    class ListData extends NetworkStructDataImpl implements NetworkStructData {
        private final Set<NetworkStructData> value = new HashSet<>();

        public ListData(String name) {
            super(name);
        }
    }

    @Getter
    @Setter
    @ToString
    class StringData extends NetworkStructDataImpl implements NetworkStructData {
        private String value;

        public StringData(String name) {
            super(name);
        }
    }

    @Getter
    @Setter
    @ToString
    class ResourceData extends NetworkStructDataImpl implements NetworkStructData {
        private Set<ResourceType> resourceTypes;

        public ResourceData(String name) {
            this(name, new HashSet<>());
        }

        public ResourceData(String name, Set<ResourceType> resourceTypes) {
            super(name);
            this.resourceTypes = new HashSet<>(resourceTypes);
        }
    }

    @Getter
    @ToString
    class ConnectionSelectData extends NetworkStructDataImpl implements NetworkStructData {
        @Setter
        private boolean isInverted = true;
        private final IntHashSet selectedConnections = new IntHashSet();

        public boolean isDisabled(StructureControl structure) {
            return !isEnabled(structure);
        }

        public boolean isEnabled(StructureControl structure) {
            return isInverted != selectedConnections.contains(structure.id());
        }

        public ConnectionSelectData(String name) {
            super(name);
        }
    }

    @Getter
    @ToString
    class WorkloadData extends NetworkStructDataImpl implements NetworkStructData {
        private final int structId;

        public float load() {
            return GameCtx.instance().getWorkloadProvider().loadOf(structId);
        }

        public WorkloadData(String name, int structId) {
            super(name);
            this.structId = structId;
        }
    }

    @Getter
    @ToString
    class BalancingData extends NetworkStructDataImpl implements NetworkStructData {
        private final Map<ResourceType, IntFloatHashMap> table = new HashMap<>() {{
            for (ResourceType value : ResourceType.VALUES)
                put(value, new IntFloatHashMap());
        }};
        public BalancingData(String name) {
            super(name);
        }
    }
}