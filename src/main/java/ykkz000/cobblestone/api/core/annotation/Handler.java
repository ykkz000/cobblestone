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

package ykkz000.cobblestone.api.core.annotation;

import java.lang.annotation.*;

/**
 * Annotation for methods that should be automatically registered as event listeners.
 *
 * @see Listener
 * @author ykkz000
 * @apiNote The method must be static.
 * @since ${devVersion}
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
@Documented
@Componentizable
public @interface Handler {
    /**
     * The class of the event.
     * @return The class of the event. Such as {@link net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents}
     */
    Class<?> eventsClass();

    /**
     * The field name of the event.
     * @return The field name of the event. Such as {@link net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents#AFTER_RESPAWN}
     * @apiNote The field must be static. And the type of the field must be {@link net.fabricmc.fabric.api.event.Event}. The parameterized type of the event must be a functional interface (and it should be annotated with {@link FunctionalInterface}).
     */
    String fieldName();
}
