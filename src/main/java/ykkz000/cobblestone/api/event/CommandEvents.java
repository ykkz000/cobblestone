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

import com.mojang.brigadier.ParseResults;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.util.ActionResult;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class CommandEvents {
    public static final Event<BeforeCommandExecute> BEFORE_COMMAND_EXECUTE = EventFactory.createArrayBacked(BeforeCommandExecute.class,
            (listeners) -> (parse) -> {
                for (BeforeCommandExecute listener : listeners) {
                    ActionResult result = listener.beforeCommandExecute(parse);
                    if (result != ActionResult.PASS) {
                        return result;
                    }
                }
                return ActionResult.SUCCESS;
            });
    public static final Event<AfterCommandExecute> AFTER_COMMAND_EXECUTE = EventFactory.createArrayBacked(AfterCommandExecute.class,
            (listeners) -> (parse) -> {
                for (AfterCommandExecute listener : listeners) {
                    listener.afterCommandExecute(parse);
                }
            });
    @FunctionalInterface
    public interface BeforeCommandExecute {
        ActionResult beforeCommandExecute(ParseResults<?> parse);
    }
    @FunctionalInterface
    public interface AfterCommandExecute {
        void afterCommandExecute(ParseResults<?> parse);
    }
}
