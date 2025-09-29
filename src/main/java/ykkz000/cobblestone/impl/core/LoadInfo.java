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

import org.jetbrains.annotations.NotNull;
import ykkz000.cobblestone.impl.core.asm.ClassInfo;

public record LoadInfo(int priority, ClassInfo classInfo) implements Comparable<LoadInfo>{
    @Override
    public int compareTo(@NotNull LoadInfo o) {
        return Integer.compare(this.priority, o.priority);
    }
}
