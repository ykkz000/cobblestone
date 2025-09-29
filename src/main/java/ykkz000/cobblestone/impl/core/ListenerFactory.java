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

import lombok.AllArgsConstructor;
import net.fabricmc.fabric.api.event.Event;
import ykkz000.cobblestone.api.core.annotation.Handler;
import ykkz000.cobblestone.impl.core.exception.EventException;

import java.lang.reflect.*;

/**
 * Listener factory.
 *
 * @author ykkz000
 */
@AllArgsConstructor
public class ListenerFactory {
    private final ModContext context;

    /**
     * Process a listener class.
     *
     * @param clazz The listener class
     */
    public void process(Class<?> clazz) throws NoSuchFieldException, InvocationTargetException, IllegalAccessException, NoSuchMethodException, EventException {
        Method[] declaredMethods = clazz.getDeclaredMethods();
        for (Method declaredMethod : declaredMethods) {
            if (declaredMethod.isAnnotationPresent(Handler.class)) {
                processHandler(declaredMethod);
            }
        }
    }

    private void processHandler(Method handlerMethod) throws NoSuchFieldException, IllegalAccessException, NoSuchMethodException, InvocationTargetException, EventException {
        EventUtils.validateHandler(handlerMethod);
        handlerMethod.setAccessible(true);
        Handler handler = handlerMethod.getAnnotation(Handler.class);
        Class<?> eventsClass = handler.eventsClass();
        Field eventField = eventsClass.getDeclaredField(handler.fieldName());
        eventField.setAccessible(true);
        Class<?> eventListenerClass = EventUtils.getListenerClass(eventField);
        Object proxyHandler = Proxy.newProxyInstance(this.context.mainClass.getClassLoader(), new Class[]{eventListenerClass}, (proxy, method, args) -> switch (method.getName()) {
            case "equals" -> proxy == args[0];
            case "hashCode" -> System.identityHashCode(proxy);
            case "toString" -> proxy.getClass().getName() + "@" + Integer.toHexString(System.identityHashCode(proxy));
            default -> handlerMethod.invoke(null, args);
        });
        Event<?> event = (Event<?>) eventField.get(null);
        Method registerMethod = Event.class.getDeclaredMethod("register", Object.class); // Here should not use getClass() because the implement class of Event may be not public. If using getClass(), here should add registerMethod.setAccessible(true).
        registerMethod.invoke(event, proxyHandler);
    }
}
