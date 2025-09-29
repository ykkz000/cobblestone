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

package ykkz000.cobblestone.api.core;

import com.mojang.logging.LogUtils;
import lombok.SneakyThrows;
import net.fabricmc.api.*;
import org.slf4j.Logger;
import ykkz000.cobblestone.api.core.annotation.*;
import ykkz000.cobblestone.impl.core.*;
import ykkz000.cobblestone.impl.core.asm.ASMHelper;

/**
 * The start point of the mod. You may only need to add this code to your mod's main class on every side:
 * <code>
 * <pre>
 *     public void onInitialize() {
 *         new ModBoot(ThisMain.class).start();
 *     }
 *
 *     public void onInitializeClient() {
 *        new ModBoot(ThisClientMain.class).start();
 *     }
 *
 *     public void onInitializeServer() {
 *         new ModBoot(ThisDedicatedServerMain.class).start();
 *     }
 * </pre>
 * </code>
 *
 * @author ykkz000
 * @since 1.0
 */
public class ModBoot {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final ModContext context;
    private final ClassScanner classScanner;
    private final ConfigurationFactory configurationFactory;
    private final ListenerFactory listenerFactory;

    private final EnvType envType;

    public ModBoot(Class<?> mainClass) {
        this.context = new ModContext(mainClass);
        this.classScanner = new ClassScanner(new ASMHelper(this.context));
        this.configurationFactory = new ConfigurationFactory();
        this.listenerFactory = new ListenerFactory(this.context);
        if (ModInitializer.class.isAssignableFrom(mainClass)) {
            this.envType = null;
        } else if (ClientModInitializer.class.isAssignableFrom(mainClass)) {
            this.envType = EnvType.CLIENT;
        } else if (DedicatedServerModInitializer.class.isAssignableFrom(mainClass)) {
            this.envType = EnvType.SERVER;
        } else {
            throw new IllegalArgumentException("The main class must implement ModInitializer, ClientModInitializer or DedicatedServerModInitializer");
        }
    }

    /**
     * Start the mod.
     */
    @SneakyThrows
    public void start() {
        classScanner.scan(context.mainClass.getPackage().getName(), context.mainClass,
                classInfo -> {
                    if (classInfo.getAnnotation(Autoload.class, false).isEmpty()) {
                        return false;
                    }
                    return switch (envType) {
                        case null -> classInfo.getAnnotation(Environment.class, false).isEmpty();
                        case CLIENT, SERVER ->
                                classInfo.getAnnotation(Environment.class, false).map(annotationInfo -> envType.equals(annotationInfo.get("value"))).orElse(false);
                    };
                }, classInfo -> {
                    LOGGER.info("Scanned class: {}", classInfo.className());
                    classInfo.getAnnotation(Autoload.class, false).ifPresent(annotationInfo -> context.loadInfos.add(new LoadInfo((Integer) annotationInfo.get("priority"), classInfo)));
                });
        for (LoadInfo loadInfo : context.loadInfos) {
            Class<?> clazz = Class.forName(loadInfo.classInfo().className());
            if (loadInfo.classInfo().getAnnotation(Configuration.class, false).isPresent()) {
                configurationFactory.process(clazz);
            }
            if (loadInfo.classInfo().getAnnotation(Listener.class, false).isPresent()) {
                listenerFactory.process(clazz);
            }
        }
    }
}
