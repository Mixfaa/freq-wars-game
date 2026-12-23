package com.mixfa.freq_wars.internal.logic.player;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;

import java.util.function.IntPredicate;

import static org.lwjgl.glfw.GLFW.*;

/** GLFW key tokens refer to physical US key positions regardless of the active layout. */
public final class MovementKeys {
    private final IntPredicate held;
    private final IntPredicate justPressed;

    public MovementKeys(long window) {
        this(key -> glfwGetKey(window, key) == GLFW_PRESS,
                Gdx.input::isKeyJustPressed);
    }

    MovementKeys(IntPredicate held, IntPredicate justPressed) {
        this.held = held;
        this.justPressed = justPressed;
    }

    int horizontal() {
        return Boolean.compare(held.test(GLFW_KEY_D), held.test(GLFW_KEY_A));
    }

    int vertical() {
        return Boolean.compare(held.test(GLFW_KEY_W), held.test(GLFW_KEY_S));
    }

    boolean attackPressed() {
        return justPressed.test(Input.Keys.F);
    }

    boolean dashPressed() {
        return justPressed.test(Input.Keys.SPACE);
    }
}
