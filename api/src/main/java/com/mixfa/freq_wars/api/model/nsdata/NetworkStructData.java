package com.mixfa.freq_wars.api.model.nsdata;

import com.mixfa.freq_wars.api.model.Game;
import com.mixfa.freq_wars.api.model.GameConstants;
import com.mixfa.freq_wars.api.model.GameCtx;
import com.mixfa.freq_wars.api.model.ResourceType;
import com.mixfa.freq_wars.api.model.control.NetworkStructure;
import com.mixfa.freq_wars.api.model.control.OnTickListener;
import com.mixfa.freq_wars.api.model.control.ResourceProcessingUnit;
import com.mixfa.freq_wars.api.model.control.StructureControl;
import lombok.*;

import java.util.*;
import java.util.function.Function;

public interface NetworkStructData {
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
    class ObjectData extends NetworkStructDataImpl implements NetworkStructData {
        private Object value;

        public ObjectData(String name) {
            super(name);
        }
    }

    @Getter
    @Setter
    @ToString
    class BooleanData extends NetworkStructDataImpl implements NetworkStructData {
        private boolean value;

        public BooleanData(String name) {
            super(name);
        }
    }

    @Getter
    @ToString
    class ListData extends NetworkStructDataImpl implements NetworkStructData {
        private final List<NetworkStructData> value = new ArrayList<>();

        public ListData(String name) {
            super(name);
        }
    }

    @Getter
    @Setter
    @ToString
    class EnumData extends NetworkStructDataImpl implements NetworkStructData {
        private Object value;
        private Object[] values;

        public EnumData(String name) {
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

        public ResourceData(String name, Set<ResourceType> resourceTypes) {
            super(name);
            this.resourceTypes = resourceTypes;
        }
    }

    @Getter
    @ToString
    class ConnectionSelectData extends NetworkStructDataImpl implements NetworkStructData {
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


    @Getter
    @ToString
    class WorkloadData extends NetworkStructDataImpl implements NetworkStructData, OnTickListener {
        private int tickCounter = 0;
        private int ticksWorked = 0;
        private int ticksWorkedPrev = 0;
        private final ResourceProcessingUnit rpu;

        public float load() {
            return (float) ticksWorkedPrev / GameConstants.TICKS_PER_SECOND;
        }

        private void resetTickCounter() {
            ticksWorkedPrev = ticksWorked;
            tickCounter = 0;
            ticksWorked = 0;
        }

        public WorkloadData(String name, ResourceProcessingUnit rpu) {
            super(name);
            this.rpu = rpu;
            GameCtx.instance().registerWeakOnTickListener(this);
        }

        @Override
        public void onTick(float deltaTime) {
            ++tickCounter;

            if (rpu.isWorking())
                ++ticksWorked;


            if (tickCounter == GameConstants.TICKS_PER_SECOND) {
                resetTickCounter();
            }
        }
    }
}