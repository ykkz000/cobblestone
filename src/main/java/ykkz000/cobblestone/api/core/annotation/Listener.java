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
 * Annotation for classes that should be automatically loaded and those classes' methods with {@link Handler} annotation will be automatically registered as event listeners. The priority is 1.
 * <p>
 * <code>
 * <pre>
 * &#064;Listener
 * public class ExampleController {
 *      &#064;Handler(eventsClass = ServerPlayerEvents.class, fieldName = "AFTER_RESPAWN")
 *      protected static void afterRespawn(ServerPlayerEntity oldPlayer, ServerPlayerEntity newPlayer, boolean alive) {
 *          // Your code
 *      }
 * }
 * </pre>
 * </code>
 * </p>
 * @author ykkz000
 * @see Handler
 * @since ${devVersion}
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Documented
@Componentizable
@Autoload(priority = 1)
public @interface Listener {
}
