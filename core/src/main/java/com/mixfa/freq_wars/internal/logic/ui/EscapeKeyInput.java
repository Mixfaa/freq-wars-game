package com.mixfa.freq_wars.internal.logic.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;

/** Routes one Escape key press to at most one UI action per frame. */
public final class EscapeKeyInput {
    private static boolean consumed;

    private EscapeKeyInput() {}

    public static void beginFrame() {
        consumed = false;
    }

    public static boolean consumePress() {
        if (consumed || !Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) return false;
        consumed = true;
        return true;
    }
}
