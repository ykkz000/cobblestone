/*
 * Cobblestone API
 * Copyright (C) 2025  ykkz000
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package ykkz000.cobblestone.api.event;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.util.ActionResult;

/**
 * Contains events that are triggered on the living entity when it is damaged.
 *
 * @author ykkz000
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class LivingEntityCombatEvents {
    public static final Event<BeforeDamage> BEFORE_DAMAGE = EventFactory.createArrayBacked(BeforeDamage.class,
            (listeners) -> (victim, source, amount) -> {
                for (BeforeDamage listener : listeners) {
                    ActionResult result = listener.beforeBeDamage(victim, source, amount);
                    if (result != ActionResult.PASS) {
                        return result;
                    }
                }
                return ActionResult.SUCCESS;
            });
    public static final Event<AfterDamage> AFTER_DAMAGE = EventFactory.createArrayBacked(AfterDamage.class,
            (listeners) -> (victim, source, amount) -> {
                for (AfterDamage listener : listeners) {
                    listener.afterBeDamage(victim, source, amount);
                }
            });

    @FunctionalInterface
    public interface BeforeDamage {
        /**
         * Called before the victim be damaged.
         *
         * @param victim The victim
         * @param source The source
         * @param amount The amount
         * @return The result.<br/>If the result is not {@link ActionResult#PASS}, the next listener will not be called. And if the result is not {@link ActionResult#SUCCESS}, the damage will be cancelled.
         */
        ActionResult beforeBeDamage(LivingEntity victim, DamageSource source, float amount);
    }

    @FunctionalInterface
    public interface AfterDamage {
        /**
         * Called after the victim be damaged.
         *
         * @param victim The victim
         * @param source The source
         * @param amount The amount
         */
        void afterBeDamage(LivingEntity victim, DamageSource source, float amount);
    }
}
