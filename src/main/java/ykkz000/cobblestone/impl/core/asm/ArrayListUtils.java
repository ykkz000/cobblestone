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

package ykkz000.cobblestone.impl.core.asm;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Utility for transforming arrays to lists.
 *
 * @author ykkz000
 */
public final class ArrayListUtils {
    /**
     * Transform a byte array to a list of bytes.
     *
     * @param bytes Byte array
     * @return List of bytes
     */
    public static List<Byte> asArrayList(byte[] bytes) {
        if (bytes == null) {
            return new ArrayList<>();
        }
        List<Byte> list = new ArrayList<>(bytes.length);
        for (byte b : bytes) {
            list.add(b);
        }
        return list;
    }

    /**
     * Transform a boolean array to a list of booleans.
     *
     * @param booleans Boolean array
     * @return List of booleans
     */
    public static List<Boolean> asArrayList(boolean[] booleans) {
        if (booleans == null) {
            return new ArrayList<>();
        }
        List<Boolean> list = new ArrayList<>(booleans.length);
        for (boolean b : booleans) {
            list.add(b);
        }
        return list;
    }

    /**
     * Transform a short array to a list of shorts.
     *
     * @param shorts Short array
     * @return List of shorts
     */
    public static List<Short> asArrayList(short[] shorts) {
        if (shorts == null) {
            return new ArrayList<>();
        }
        List<Short> list = new ArrayList<>(shorts.length);
        for (short s : shorts) {
            list.add(s);
        }
        return list;
    }

    /**
     * Transform a char array to a list of characters.
     *
     * @param chars Char array
     * @return List of characters
     */
    public static List<Character> asArrayList(char[] chars) {
        if (chars == null) {
            return new ArrayList<>();
        }
        List<Character> list = new ArrayList<>(chars.length);
        for (char c : chars) {
            list.add(c);
        }
        return list;
    }

    /**
     * Transform an int array to a list of integers.
     *
     * @param ints Int array
     * @return List of integers
     */
    public static List<Integer> asArrayList(int[] ints) {
        if (ints == null) {
            return new ArrayList<>();
        }
        List<Integer> list = new ArrayList<>(ints.length);
        for (int i : ints) {
            list.add(i);
        }
        return list;
    }

    /**
     * Transform a long array to a list of longs.
     *
     * @param longs Long array
     * @return List of longs
     */
    public static List<Long> asArrayList(long[] longs) {
        if (longs == null) {
            return new ArrayList<>();
        }
        List<Long> list = new ArrayList<>(longs.length);
        for (long l : longs) {
            list.add(l);
        }
        return list;
    }

    /**
     * Transform a float array to a list of floats.
     *
     * @param floats Float array
     * @return List of floats
     */
    public static List<Float> asArrayList(float[] floats) {
        if (floats == null) {
            return new ArrayList<>();
        }
        List<Float> list = new ArrayList<>(floats.length);
        for (float f : floats) {
            list.add(f);
        }
        return list;
    }

    /**
     * Transform a double array to a list of doubles.
     *
     * @param doubles Double array
     * @return List of doubles
     */
    public static List<Double> asArrayList(double[] doubles) {
        if (doubles == null) {
            return new ArrayList<>();
        }
        List<Double> list = new ArrayList<>(doubles.length);
        for (double d : doubles) {
            list.add(d);
        }
        return list;
    }

    /**
     * Transform an array to a list.
     *
     * @param array Array
     * @param <T>   Type of the array
     * @return List
     */
    public static <T> List<T> asArrayList(T[] array) {
        if (array == null) {
            return new ArrayList<>();
        }
        List<T> list = new ArrayList<>(array.length);
        list.addAll(Arrays.asList(array));
        return list;
    }
}
