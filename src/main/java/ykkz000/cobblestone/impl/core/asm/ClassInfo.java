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

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * A record of a class. This record contains the name of the class and the annotations of the class.
 *
 * @param className            The name of the class
 * @param visibleAnnotations   The annotations of the class (RetentionPolicy.RUNTIME)
 * @param invisibleAnnotations The invisible annotations of the class
 * @author ykkz000
 */
public record ClassInfo(String className, Map<Class<?>, AnnotationInfo> visibleAnnotations,
                        Map<Class<?>, AnnotationInfo> invisibleAnnotations) {
    public ClassInfo(String className, Map<Class<?>, AnnotationInfo> visibleAnnotations, Map<Class<?>, AnnotationInfo> invisibleAnnotations) {
        this.className = className;
        this.visibleAnnotations = Map.copyOf(visibleAnnotations);
        this.invisibleAnnotations = Map.copyOf(invisibleAnnotations);
    }

    /**
     * Get the annotation of the class.
     *
     * @param annotationClass The class of the annotation
     * @param invisible       Whether the annotation is invisible
     * @return The annotation
     */
    public Optional<AnnotationInfo> getAnnotation(Class<?> annotationClass, boolean invisible) {
        return Optional.ofNullable(invisible ? this.invisibleAnnotations.get(annotationClass) : this.visibleAnnotations.get(annotationClass));
    }

    /**
     * Get a builder for {@link ClassInfo}.
     *
     * @return The builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder for {@link ClassInfo}.
     */
    public static class Builder {
        private String className;
        private final Map<Class<?>, AnnotationInfo> visibleAnnotations;
        private final Map<Class<?>, AnnotationInfo> invisibleAnnotations;

        private Builder() {
            this.className = null;
            this.visibleAnnotations = new HashMap<>();
            this.invisibleAnnotations = new HashMap<>();
        }

        /**
         * Set the name of the class.
         *
         * @param name The name of the class
         * @return This builder for chaining
         */
        public Builder className(String name) {
            this.className = name;
            return this;
        }

        /**
         * Set the annotation of the class.
         *
         * @param annotationInfo The annotation info
         * @param invisible      Whether the annotation is invisible
         * @return This builder for chaining
         */
        public Builder annotation(AnnotationInfo annotationInfo, boolean invisible) {
            (invisible ? this.invisibleAnnotations : this.visibleAnnotations).put(annotationInfo.annotationClass(), annotationInfo);
            return this;
        }

        /**
         * Check if the class contains an annotation.
         *
         * @param annotationClass The class of the annotation
         * @param invisible       Whether the annotation is invisible
         * @return True if the class contains the annotation, false otherwise
         */
        public boolean containsAnnotation(Class<?> annotationClass, boolean invisible) {
            return (invisible ? this.invisibleAnnotations : this.visibleAnnotations).containsKey(annotationClass);
        }

        /**
         * Build the class.
         *
         * @return The class info
         */
        public ClassInfo build() {
            return new ClassInfo(this.className, this.visibleAnnotations, this.invisibleAnnotations);
        }
    }
}
