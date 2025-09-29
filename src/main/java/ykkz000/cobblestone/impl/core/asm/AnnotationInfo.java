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
            Method method = this.annotationClass.getDeclaredMethod(key);
            // Todo: Transform the default value
            return method.getDefaultValue();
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
}
