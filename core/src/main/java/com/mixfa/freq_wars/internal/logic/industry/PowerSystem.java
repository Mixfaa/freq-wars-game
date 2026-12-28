package com.mixfa.freq_wars.internal.logic.industry;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.mixfa.freq_wars.api.core.GameConstants;
import com.mixfa.freq_wars.internal.logic.controlunit.ControlUnitComponent;
import com.mixfa.freq_wars.internal.logic.core.LogicEntitySystem;
import com.mixfa.freq_wars.internal.logic.core.shared.InitializableSystem;
import com.mixfa.freq_wars.internal.logic.health.component.HealthComponent;
import com.mixfa.freq_wars.internal.logic.structure.component.StructureComponent;

import java.util.ArrayList;
import java.util.IdentityHashMap;

public final class PowerSystem extends LogicEntitySystem implements InitializableSystem {
    private static final Family NODES = Family.all(StructureComponent.class).get();
    private static final int SECOND = GameConstants.TICKS_PER_SECOND;
    public static final int PERIOD = 120 * SECOND;
    private final IdentityHashMap<Entity, Grid> membership = new IdentityHashMap<>();
    private final ArrayList<Grid> grids = new ArrayList<>();
    private final ArrayList<Entity> queue = new ArrayList<>();
    private int time;
    public int gridCount, generation, demand, offline;

    public static final class Grid {
        public int generation, demand, served;
        public long stored, capacity;
        private final ArrayList<BatteryComponent> batteries = new ArrayList<>();
        private final ArrayList<Entity> essential = new ArrayList<>();
        private final ArrayList<Entity> industrial = new ArrayList<>();

        private void clear() {
            generation = demand = served = 0;
            stored = capacity = 0;
            batteries.clear();
            essential.clear();
            industrial.clear();
        }

        private void collect(Entity entity, boolean day, boolean researching) {
            var unit = ControlUnitComponent.mapper.get(entity);
            if (unit != null) {
                unit.powerLost = false;
                if (!unit.isEnabledData.value) return;
            }
            var health = HealthComponent.mapper.get(entity);
            if (health != null && !health.isWorking()) return;
            var generator = entity.getComponent(PowerComponent.Generator.class);
            if (generator != null) generation += generator.output(day);
            var battery = entity.getComponent(BatteryComponent.class);
            if (battery != null) {
                batteries.add(battery);
                stored += battery.charge;
                capacity += BatteryComponent.CAPACITY;
            }
            var consumer = entity.getComponent(PowerComponent.Consumer.class);
            if (consumer == null) return;
            switch (consumer.priority()) {
                case LAB -> {
                    if (researching) {
                        demand += consumer.kilowatts();
                        served += consumer.kilowatts();
                    }
                }
                case ESSENTIAL -> essential.add(entity);
                case INDUSTRIAL -> industrial.add(entity);
            }
        }

        private int allocate(ArrayList<Entity> loads) {
            int offline = 0;
            for (int i = 0; i < loads.size(); i++) {
                var entity = loads.get(i);
                int kilowatts = entity.getComponent(PowerComponent.Consumer.class).kilowatts();
                demand += kilowatts;
                if (served + kilowatts <= generation + stored) served += kilowatts;
                else {
                    ControlUnitComponent.mapper.get(entity).powerLost = true;
                    offline++;
                }
            }
            return offline;
        }

        private void balance() {
            int surplus = generation - served;
            for (int i = 0; i < batteries.size() && surplus != 0; i++) {
                var battery = batteries.get(i);
                int change = Math.clamp(surplus, -battery.charge, BatteryComponent.CAPACITY - battery.charge);
                battery.charge += change;
                stored += change;
                surplus -= change;
            }
        }
    }

    public Grid grid(Entity entity) { return membership.get(entity); }
    public int time() { return time; }
    public boolean day() { return time < PERIOD / 2; }
    public int secondsLeft() { return (PERIOD / 2 - time % (PERIOD / 2) + SECOND - 1) / SECOND; }
    public void restore(int ticks) { time = ticks; }

    @Override
    public void initialize(int seed) {
        time = 0;
        membership.clear();
        grids.clear();
        queue.clear();
        gridCount = generation = demand = offline = 0;
    }

    @Override
    public void processLogic(float deltaTime) {
        calculate(true);
        time = (time + 1) % PERIOD;
    }

    /** A frozen world still previews edits without moving energy or the sun. */
    public void calculate(boolean simulate) {
        var research = getEngine().getSystem(ResearchSystem.class);
        boolean researching = research != null && research.active() != null;
        membership.clear();
        gridCount = generation = demand = offline = 0;
        var nodes = getEngine().getEntitiesFor(NODES);
        for (int n = 0; n < nodes.size(); n++) {
            var root = nodes.get(n);
            if (membership.containsKey(root)) continue;
            if (gridCount == grids.size()) grids.add(new Grid());
            var grid = grids.get(gridCount++);
            grid.clear();
            queue.clear();
            queue.add(root);
            membership.put(root, grid);
            for (int i = 0; i < queue.size(); i++) {
                var entity = queue.get(i);
                var structure = StructureComponent.mapper.get(entity);
                grid.collect(entity, day(), researching);
                var ports = structure.structControl.ports().getAllEntities();
                for (int j = 0; j < ports.size(); j++) {
                    var other = ports.get(j);
                    if (membership.putIfAbsent(other, grid) == null) queue.add(other);
                }
            }
            offline += grid.allocate(grid.essential);
            offline += grid.allocate(grid.industrial);
            if (simulate) grid.balance();
            generation += grid.generation;
            demand += grid.demand;
        }
        // Disconnected grids can merge after rewiring. Release stale references.
        while (grids.size() > gridCount) grids.removeLast();
        queue.clear();
    }
}
