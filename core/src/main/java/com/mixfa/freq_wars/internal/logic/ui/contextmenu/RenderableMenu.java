package com.mixfa.freq_wars.internal.logic.ui.contextmenu;

@FunctionalInterface
public interface RenderableMenu {
    /**
     * @return true if menu is closed
     */
    boolean render();

    /** Called when the menu closes or is replaced to release any native/UI resources. */
    default void close() {
    }
}