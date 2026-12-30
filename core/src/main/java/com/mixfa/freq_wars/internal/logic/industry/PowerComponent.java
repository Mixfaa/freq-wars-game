package com.mixfa.freq_wars.internal.logic.industry;

import com.badlogic.ashley.core.Component;

/** Immutable capabilities shared by all instances of a definition. Rebuilt on load. */
public sealed interface PowerComponent extends Component {
    record Generator(int kilowatts, boolean daylightOnly) implements PowerComponent {
        public int output(boolean day) { return day || !daylightOnly ? kilowatts : (int)(kilowatts * 0.3f); }
    }

    enum Priority { LAB, ESSENTIAL, INDUSTRIAL }
    record Consumer(int kilowatts, Priority priority) implements PowerComponent {}
}
