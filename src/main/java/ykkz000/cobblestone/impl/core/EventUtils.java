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

package ykkz000.cobblestone.impl.core;

import net.fabricmc.fabric.api.event.Event;
import ykkz000.cobblestone.impl.core.exception.EventException;

import java.lang.reflect.*;

/**
 * Utils for event.
 *
 * @author ykkz000
 */
public final class EventUtils {
    /**
     * Validate a handler.
     * @param method The method
     */
    public static void validateHandler(Method method) {
        if (!Modifier.isStatic(method.getModifiers())) {
            throw new IllegalArgumentException("The method %s is registered as an event handler, but it is not static.".formatted(method));
        }
    }

    /**
     * Get the listener class of an event.
     * @param eventField The event field
     * @return The listener class
     */
    public static Class<?> getListenerClass(Field eventField) throws EventException {
        if (!Modifier.isStatic(eventField.getModifiers())) {
            throw new EventException("The field %s is registered as an event, but it is not static.".formatted(eventField));
        }
        Type eventType = eventField.getGenericType();
        if (!(eventType instanceof ParameterizedType parameterizedEventType) || !(parameterizedEventType.getRawType() instanceof Class<?> eventClass) || !Event.class.isAssignableFrom(eventClass)) {
            throw new EventException("The event type %s is not an event".formatted(eventType));
        }
        Type[] eventListenerTypes = parameterizedEventType.getActualTypeArguments();
        if (eventListenerTypes.length != 1) {
            throw new EventException("The event type %s is an event, but it has multiple event listener types. It should not happen.".formatted(eventType));
        }
        Type eventListenerType = eventListenerTypes[0];
        if (eventListenerType instanceof ParameterizedType) {
            throw new EventException("The event type %s is an event, but it has a parameterized event listener type. At this time, it is not supported.".formatted(eventType));
        }
        if (!(eventListenerType instanceof Class<?> eventListenerClass)) {
            throw new EventException("The event type %s is an event, but it has a non-class event listener type.".formatted(eventType));
        }
        if (!eventListenerClass.isAnnotationPresent(FunctionalInterface.class)) {
            throw new EventException("The event type %s is an event, but its event listener type %s is not a functional interface.".formatted(eventType, eventListenerClass));
        }
        return eventListenerClass;
    }
}
