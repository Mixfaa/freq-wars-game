package com.mixfa.freq_wars.internal.logic.industry;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.EntitySystem;
import com.mixfa.freq_wars.api.core.GameConstants;
import com.mixfa.freq_wars.api.enumeration.ResourceType;
import com.mixfa.freq_wars.internal.logic.core.shared.InitializableSystem;
import com.mixfa.freq_wars.internal.logic.events.GameEvent;
import com.mixfa.freq_wars.internal.logic.events.GameEvents;
import com.mixfa.freq_wars.internal.logic.statistics.RollingMetric;

import java.util.Arrays;

public final class ProductionStats extends EntitySystem implements InitializableSystem {
    private final RollingMetric[] made = metrics(), spent = metrics();
    private final GameEvents events;
    private GameEvents.Subscription produced, consumed;
    private int ticks;

    public ProductionStats(GameEvents events) {
        super(Integer.MAX_VALUE);
        this.events = events;
    }

    private static RollingMetric[] metrics() {
        var metrics = new RollingMetric[ResourceType.VALUES.length];
        Arrays.setAll(metrics, _ -> new RollingMetric(60));
        return metrics;
    }

    @Override public void addedToEngine(Engine engine) {
        super.addedToEngine(engine);
        produced = events.subscribe(GameEvent.Produced.class, e -> made[e.resource().ordinal()].add(e.amount()));
        consumed = events.subscribe(GameEvent.Spent.class, e -> spent[e.resource().ordinal()].add(e.amount()));
    }

    @Override public void removedFromEngine(Engine engine) {
        produced.close();
        consumed.close();
        super.removedFromEngine(engine);
    }

    public int seconds() { return made[0].size(); }
    public double madePerMinute(ResourceType type) { return made[type.ordinal()].average() * 60; }
    public double spentPerMinute(ResourceType type) { return spent[type.ordinal()].average() * 60; }

    @Override public void update(float deltaTime) {
        if (++ticks < GameConstants.TICKS_PER_SECOND) return;
        ticks = 0;
        for (var metric : made) metric.commit();
        for (var metric : spent) metric.commit();
    }

    @Override public void initialize(int seed) {
        ticks = 0;
        for (var metric : made) metric.reset();
        for (var metric : spent) metric.reset();
    }
}
