package com.mixfa.freq_wars.internal.logic.core.function;

import com.badlogic.ashley.core.Entity;
import com.mixfa.freq_wars.internal.logic.damage.component.DamageComponent;
import com.mixfa.freq_wars.internal.logic.jammer.component.JammerComponent;
import com.mixfa.freq_wars.internal.logic.position.component.PositionComponent;
import com.mixfa.freq_wars.internal.utils.Utils;

public sealed interface EntityDamagePredicate {
    boolean shouldDamage(Entity src, Entity dst, float distance);

    final class SimpleRadiusDamagePredicate implements EntityDamagePredicate {
        public static final EntityDamagePredicate instance = new SimpleRadiusDamagePredicate();

        private SimpleRadiusDamagePredicate() {
        }

        @Override
        public boolean shouldDamage(Entity src, Entity dst, float distance) {
            var srcDmgCmp = DamageComponent.mapper.get(src);

            return distance <= srcDmgCmp.maxRadius;
        }
    }

    final class JammerDamagePredicate implements EntityDamagePredicate {
        public static final EntityDamagePredicate instance = new JammerDamagePredicate();

        private JammerDamagePredicate() {
        }

        @Override
        public boolean shouldDamage(Entity src, Entity dst, float distance) {
            var srcPosCmp = PositionComponent.mapper.get(src);
            var dstPosCmp = PositionComponent.mapper.get(dst);
            var srcDmgCmp = DamageComponent.mapper.get(src);
            var jammerCmp = JammerComponent.mapper.get(src);

            var angle = Utils.angleBetween(srcPosCmp, dstPosCmp);

            double offset = (angle - jammerCmp.angle + 360) % 360;
            return offset <= JammerComponent.DAMAGE_ANGLE &&
                    distance <= srcDmgCmp.maxRadius;
        }
    }
}