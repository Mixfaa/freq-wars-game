package com.mixfa.freq_wars.internal;

/** Closing the menu restores the player's choice to run or freeze the simulation. */
public final class PauseState {
    private boolean frozen;
    private boolean menuOpen;

    public boolean paused() {
        return frozen || menuOpen;
    }

    public boolean menuOpen() {
        return menuOpen;
    }

    public void toggleMenu() {
        menuOpen = !menuOpen;
    }

    public void closeMenu() {
        menuOpen = false;
    }

    public void toggleFreeze() {
        frozen = !frozen;
    }
}
