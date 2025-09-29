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

import lombok.NonNull;
import lombok.SneakyThrows;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

/**
 * A record of an annotation. This record contains the class of the annotation and the key-value pairs of the annotation.
 *
 * @param annotationClass  The class of the annotation
 * @param annotationValues The key-value pairs of the annotation. The value may be a primitive value, a String, or an enum, an {@link AnnotationInfo}, or a list of values of one of the preceding types.
 * @author ykkz000
 */
public record AnnotationInfo(Class<?> annotationClass, Map<String, Object> annotationValues) {
    private static final Map<AnnotationPropertyIdentifier, Object> ANNOTATION_DEFAULT_VALUE = new HashMap<>();
    public AnnotationInfo(@NonNull Class<?> annotationClass, Map<String, Object> annotationValues) {
        this.annotationClass = annotationClass;
        this.annotationValues = Map.copyOf(annotationValues);
    }

    /**
     * Get the property of the annotation.
     *
     * @param key The key of the property
     * @return The property
     */
    @SneakyThrows
    public Object get(String key) {
        if (!this.annotationValues.containsKey(key)) {
            AnnotationPropertyIdentifier identifier = AnnotationPropertyIdentifier.of(this.annotationClass, key);
            if (!ANNOTATION_DEFAULT_VALUE.containsKey(identifier))
            {
                Method method = this.annotationClass.getDeclaredMethod(key);
                Object defaultValue = method.getDefaultValue();
                Object processedValue = switch (defaultValue) {
                    case byte[] bytes -> ArrayListUtils.asArrayList(bytes);
                    case boolean[] booleans -> ArrayListUtils.asArrayList(booleans);
                    case short[] shorts -> ArrayListUtils.asArrayList(shorts);
                    case char[] chars -> ArrayListUtils.asArrayList(chars);
                    case int[] ints -> ArrayListUtils.asArrayList(ints);
                    case long[] longs -> ArrayListUtils.asArrayList(longs);
                    case float[] floats -> ArrayListUtils.asArrayList(floats);
                    case double[] doubles -> ArrayListUtils.asArrayList(doubles);
                    default -> {
                        // Todo: Transform value (Array to List and Annotation to AnnotationInfo)
                        yield defaultValue; // Otherwise, return the default value.
                    }
                };
                ANNOTATION_DEFAULT_VALUE.put(identifier, processedValue);
            }
            return ANNOTATION_DEFAULT_VALUE.get(identifier);
        }
        return this.annotationValues.get(key);
    }

    /**
     * Get a builder for {@link AnnotationInfo}.
     *
     * @return The builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder for {@link AnnotationInfo}.
     */
    public static class Builder {
        private Class<?> annotationClass;
        private final Map<String, Object> annotationValues;

        private Builder() {
            this.annotationClass = null;
            this.annotationValues = new HashMap<>();
        }

        /**
         * Set the class of the annotation.
         *
         * @param annotationClass The class of the annotation
         * @return This builder for chaining
         */
        public Builder annotationClass(Class<?> annotationClass) {
            this.annotationClass = annotationClass;
            return this;
        }

        /**
         * Set the key-value pair of the annotation.
         *
         * @param key   The name of the property
         * @param value The value of the property
         * @return This builder for chaining
         */
        public Builder annotationValue(String key, Object value) {
            this.annotationValues.put(key, value);
            return this;
        }

        /**
         * Build the annotation.
         *
         * @return The annotation info
         */
        public AnnotationInfo build() {
            return new AnnotationInfo(this.annotationClass, this.annotationValues);
        }
    }

    record AnnotationPropertyIdentifier(Class<?> annotationClass, String propertyName) {
        static AnnotationPropertyIdentifier of(Class<?> annotationClass, String propertyName) {
            return new AnnotationPropertyIdentifier(annotationClass, propertyName);
        }

        @Override
        public boolean equals(Object obj) {
            if (obj instanceof AnnotationPropertyIdentifier(Class<?> aClass, String name)) {
                return this.annotationClass.equals(aClass) && this.propertyName.equals(name);
            }
            return false;
        }
    }
}
