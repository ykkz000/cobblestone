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

package ykkz000.cobblestone.test.core.test02;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ykkz000.cobblestone.api.core.ModBoot;
import ykkz000.cobblestone.api.core.annotation.Listener;
import ykkz000.cobblestone.api.core.annotation.Handler;

public class EventTest {
    private static int testCount;
    private static final Event<TestNoReturnListener> testNoReturnEvent = EventFactory.createArrayBacked(TestNoReturnListener.class, callbacks -> (a) -> {
        for (TestNoReturnListener callback : callbacks) {
            callback.onTestEvent(a);
        }
    });
    private static final Event<TestReturnListener> testReturnEvent = EventFactory.createArrayBacked(TestReturnListener.class, callbacks -> (a) -> {
        for (TestReturnListener callback : callbacks) {
            if (!callback.onTestEvent(a)) {
                return false;
            }
        }
        return true;
    });

    @FunctionalInterface
    public interface TestNoReturnListener {
        void onTestEvent(int a);
    }
    @FunctionalInterface
    public interface TestReturnListener {
        boolean onTestEvent(int a);
    }

    @Listener
    public static class TestListener {
        @Handler(eventsClass = EventTest.class, fieldName = "testNoReturnEvent")
        protected static void onTestNoReturnEvent(int a) {
            testCount = a;
        }

        @Handler(eventsClass = EventTest.class, fieldName = "testReturnEvent")
        protected static boolean onTestReturnEvent(int a) {
            return a == 1;
        }
    }

    public static class TestModInitializer implements ModInitializer {

        @Override
        public void onInitialize() {
            new ModBoot(TestModInitializer.class).start();
        }
    }

    @BeforeEach
    public void setup() {
        testCount = 0;
        TestModInitializer testModInitializer = new TestModInitializer();
        testModInitializer.onInitialize();
    }

    @Test
    public void testNoReturnEvent() {
        testNoReturnEvent.invoker().onTestEvent(1);
        Assertions.assertEquals(1, testCount);
        testNoReturnEvent.invoker().onTestEvent(2);
        Assertions.assertEquals(2, testCount);
    }

    @Test
    public void testReturnEvent() {
        Assertions.assertTrue(testReturnEvent.invoker().onTestEvent(1));
        Assertions.assertFalse(testReturnEvent.invoker().onTestEvent(2));
    }
}
