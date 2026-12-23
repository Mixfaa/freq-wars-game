package com.mixfa.freq_wars.internal;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.EntitySystem;
import com.mixfa.freq_wars.api.core.GameConstants;
import com.mixfa.freq_wars.internal.logic.core.LogicEntitySystem;
import com.mixfa.freq_wars.internal.logic.moving.MovingSystem;
import com.mixfa.freq_wars.internal.logic.moving.component.MovableComponent;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.logic.spatial.WorldSpatialIndex;
import com.mixfa.freq_wars.internal.logic.structure.MapSystem;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GameLoopTest {
    private static final float STEP = 1f / GameConstants.TICKS_PER_SECOND;
    private final Thread owner = Thread.currentThread();
    private final Engine engine = new Engine();
    private final List<Integer> renderedTicks = new ArrayList<>();
    private int ticks;
    private final GameLoop loop = new GameLoop(engine, () -> {
        assertSame(owner, Thread.currentThread());
        renderedTicks.add(ticks);
    }, e -> fail(e));

    GameLoopTest() {
        engine.addSystem(new LogicEntitySystem() {
            @Override
            public void processLogic(float deltaTime) {
                assertSame(owner, Thread.currentThread());
                assertEquals(STEP, deltaTime);
                ticks++;
            }
        });
    }

    @ParameterizedTest
    @ValueSource(ints = {30, 60, 144})
    void movementAndTicksAreIndependentOfFrameRate(int fps) {
        engine.addSystem(new MovingSystem(new MapSystem(), new WorldSpatialIndex(engine)));
        var position = PositionComponent.entity(0, 0);
        var flight = new MovableComponent(60, true);
        flight.setTarget(1000, 0);
        engine.addEntity(new Entity().add(position).add(flight));

        for (int frame = 1; frame <= fps * 10; frame++) {
            loop.frame(1f / fps, false);
            assertEquals(frame, renderedTicks.size());
            assertEquals(frame * 60 / fps, renderedTicks.getLast());
        }
        assertEquals(600, ticks);
        assertEquals(600f, position.x, 0.001f);
    }

    @Test
    void pauseKeepsFractionalTimeWithoutAccumulatingPausedTime() {
        loop.frame(STEP / 2, false);
        loop.frame(5, true);
        loop.frame(STEP / 2, false);
        assertEquals(List.of(0, 0, 1), renderedTicks);
    }

    @Test
    void frozenWorldAcceptsEditsAndStaysFrozenAfterClosingMenu() {
        var pause = new PauseState();
        pause.toggleFreeze();
        assertFalse(pause.menuOpen());
        var structure = new Entity();
        var editingLoop = new GameLoop(engine, () -> {
            if (!pause.menuOpen()) {
                if (engine.getEntities().size() == 0) engine.addEntity(structure);
                else structure.add(PositionComponent.entity(2, 3));
            }
        }, e -> fail(e));

        editingLoop.frame(5, pause.paused());
        assertSame(structure, engine.getEntities().first());
        pause.toggleMenu();
        editingLoop.frame(5, pause.paused());
        assertNull(PositionComponent.mapper.get(structure));
        pause.toggleMenu();
        editingLoop.frame(5, pause.paused());
        assertNotNull(PositionComponent.mapper.get(structure));
        assertEquals(0, ticks);

        pause.toggleFreeze();
        loop.frame(STEP, pause.paused());
        assertEquals(1, ticks);
    }

    @Test
    void resetDoesNotTransferFractionalTimeBetweenWorlds() {
        loop.frame(STEP / 2, false);
        loop.reset();
        loop.frame(STEP / 2, false);
        assertEquals(List.of(0, 0), renderedTicks);
    }

    @Test
    void longStallHasBoundedCatchUpAndNoBacklog() {
        loop.frame(10, false);
        loop.frame(0, false);
        loop.frame(STEP, false);
        assertEquals(List.of(8, 8, 9), renderedTicks);
    }

    @Test
    void pauseDoesNotEnableDisabledSystems() {
        var disabled = new EntitySystem() {
            @Override
            public void update(float deltaTime) {
                fail("Disabled system ran");
            }
        };
        engine.addSystem(disabled);
        disabled.setProcessing(false);
        loop.frame(STEP, true);
        loop.frame(STEP, false);
        assertEquals(List.of(0, 1), renderedTicks);
        assertFalse(disabled.checkProcessing());
    }

    @Test
    void failedTickStopsCatchUpButStillRenders() {
        var failure = new IllegalStateException("Failed tick");
        var errors = new ArrayList<Exception>();
        engine.addSystem(new EntitySystem() {
            @Override
            public void update(float deltaTime) {
                throw failure;
            }
        });
        var failingLoop = new GameLoop(engine, () -> renderedTicks.add(ticks), errors::add);
        failingLoop.frame(2 * STEP, false);
        assertEquals(List.of(failure), errors);
        assertEquals(List.of(1), renderedTicks);
    }
}
