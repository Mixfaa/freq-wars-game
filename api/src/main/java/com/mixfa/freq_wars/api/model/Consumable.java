package com.mixfa.freq_wars.api.model;

public interface Consumable {
    boolean consumed();

    void consume();

    abstract class BasicImpl implements Consumable {
        protected boolean consumed = false;

        @Override
        public boolean consumed() {
            return consumed;
        }

        @Override
        public void consume() {
            consumed = true;
        }
    }
}
