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

import lombok.*;
import org.objectweb.asm.*;
import ykkz000.cobblestone.impl.core.ModContext;
import ykkz000.cobblestone.api.core.annotation.Componentizable;

import java.io.IOException;
import java.io.InputStream;
import java.lang.constant.ClassDesc;
import java.util.*;

/**
 * ASM helper.
 *
 * @author ykkz000
 */
@AllArgsConstructor
public final class ASMHelper {
    private final ModContext context;

    /**
     * Get a class by a string that represents a class type descriptor.
     *
     * @param descriptor The string that represents a class type descriptor
     * @return The class
     * @throws ClassNotFoundException If the class is not found
     */
    public Class<?> getClassByDescriptor(String descriptor) throws ClassNotFoundException {
        ClassDesc classDesc = ClassDesc.ofDescriptor(descriptor);
        String className = classDesc.packageName() + "." + classDesc.displayName();
        return Class.forName(className);
    }

    /**
     * Read a class info from an input stream.
     *
     * @param inputStream The input stream
     * @return The class info
     * @throws IOException If an IO error occurs
     */
    public ClassInfo readClassInfo(InputStream inputStream) throws IOException {
        ClassInfo.Builder classInfoBuilder = ClassInfo.builder();
        List<Class<?>> componentizeAnnotationClasses = new ArrayList<>();
        visitClass(inputStream, new ClassVisitor(Opcodes.ASM9) {
            @Override
            public void visit(int version, int access, String name, String signature, String superName, String[] interfaces) {
                classInfoBuilder.className(name.replaceAll("/", "."));
            }

            @SneakyThrows
            @Override
            public AnnotationVisitor visitAnnotation(String descriptor, boolean visible) {
                return new AnnotationInfoVisitor(descriptor) {
                    @Override
                    public void visitEnd() {
                        super.visitEnd();
                        classInfoBuilder.annotation(this.annotationInfo, !visible);
                        if (this.annotationInfo.annotationClass().isAnnotationPresent(Componentizable.class)) {
                            componentizeAnnotationClasses.add(this.annotationInfo.annotationClass());
                        }
                    }
                };
            }
        });
        for (Class<?> componentizeAnnotationClass : componentizeAnnotationClasses) {
            Map<Class<?>, AnnotationInfo> componentizeAnnotationInfos = getComponentizeAnnotationDefaultAnnotations(componentizeAnnotationClass);
            for (Class<?> subComponentizeAnnotationClass : componentizeAnnotationInfos.keySet()) {
                if (!classInfoBuilder.containsAnnotation(subComponentizeAnnotationClass, false)) { // Only the first one is valid.
                    classInfoBuilder.annotation(componentizeAnnotationInfos.get(subComponentizeAnnotationClass), false);
                }
            }
        }
        return classInfoBuilder.build();
    }

    private void visitClass(InputStream inputStream, ClassVisitor classVisitor) throws IOException {
        ClassReader classReader = new ClassReader(inputStream);
        classReader.accept(classVisitor, 0);
    }

    private void visitClass(Class<?> clazz, ClassVisitor classVisitor) throws IOException {
        ClassReader classReader = new ClassReader(clazz.getName());
        classReader.accept(classVisitor, 0);
    }

    private Map<Class<?>, AnnotationInfo> getComponentizeAnnotationDefaultAnnotations(Class<?> clazz) throws IOException {
        if (!context.componentizeAnnotations.containsKey(clazz)) {
            Map<Class<?>, AnnotationInfo> annotationInfos = new HashMap<>();
            visitClass(clazz, new ClassVisitor(Opcodes.ASM9) {
                @Override
                @SneakyThrows
                public AnnotationVisitor visitAnnotation(String descriptor, boolean visible) {
                    return visible ? new AnnotationInfoVisitor(descriptor) {
                        @Override
                        public void visitEnd() {
                            super.visitEnd();
                            if (this.annotationInfo.annotationClass().isAnnotationPresent(Componentizable.class)) {
                                if (!annotationInfos.containsKey(this.annotationInfo.annotationClass())) { // Only the first one is valid.
                                    annotationInfos.put(this.annotationInfo.annotationClass(), this.annotationInfo);
                                }
                            }
                        }
                    } : null;
                }
            });
            for (Class<?> subComponentizeAnnotationClass : annotationInfos.keySet()) {
                Map<Class<?>, AnnotationInfo> subAnnotationInfos = getComponentizeAnnotationDefaultAnnotations(subComponentizeAnnotationClass);
                for (Class<?> subAnnotationClass : subAnnotationInfos.keySet()) {
                    if (!annotationInfos.containsKey(subAnnotationClass)) { // Only the first one is valid.
                        annotationInfos.put(subAnnotationClass, subAnnotationInfos.get(subAnnotationClass));
                    }
                }
            }
            context.componentizeAnnotations.put(clazz, annotationInfos);
        }
        return context.componentizeAnnotations.get(clazz);
    }

    public class AnnotationInfoVisitor extends AnnotationVisitor {
        private final AnnotationInfo.Builder annotationInfoBuilder;
        private final List<Object> values;
        @Getter
        protected AnnotationInfo annotationInfo;

        public AnnotationInfoVisitor(String descriptor) throws ClassNotFoundException {
            super(Opcodes.ASM9);
            this.annotationInfoBuilder = AnnotationInfo.builder();
            this.annotationInfoBuilder.annotationClass(getClassByDescriptor(descriptor));
            this.values = null;
            this.annotationInfo = null;
        }

        public AnnotationInfoVisitor(List<Object> values) {
            super(Opcodes.ASM9);
            this.annotationInfoBuilder = null;
            this.values = values;
            this.annotationInfo = null;
        }

        @Override
        public void visit(String name, Object value) {
            Object processedValue = switch (value) {
                case byte[] bytes -> ArrayListUtils.asArrayList(bytes);
                case boolean[] booleans -> ArrayListUtils.asArrayList(booleans);
                case short[] shorts -> ArrayListUtils.asArrayList(shorts);
                case char[] chars -> ArrayListUtils.asArrayList(chars);
                case int[] ints -> ArrayListUtils.asArrayList(ints);
                case long[] longs -> ArrayListUtils.asArrayList(longs);
                case float[] floats -> ArrayListUtils.asArrayList(floats);
                case double[] doubles -> ArrayListUtils.asArrayList(doubles);
                case null, default -> value;
            };
            if (values != null) {
                values.add(processedValue);
            }
            if (annotationInfoBuilder != null) {
                annotationInfoBuilder.annotationValue(name, processedValue);
            }
        }

        @SneakyThrows
        @Override
        public AnnotationVisitor visitAnnotation(String name, String descriptor) {
            return new AnnotationInfoVisitor(descriptor) {
                @Override
                public void visitEnd() {
                    super.visitEnd();
                    if (AnnotationInfoVisitor.this.values != null) {
                        AnnotationInfoVisitor.this.values.add(this.annotationInfo);
                    }
                    if (AnnotationInfoVisitor.this.annotationInfoBuilder != null) {
                        annotationInfoBuilder.annotationValue(name, this.annotationInfo);
                    }
                }
            };
        }

        @SneakyThrows
        @Override
        public AnnotationVisitor visitArray(String name) {
            List<Object> values = new ArrayList<>();
            annotationInfoBuilder.annotationValue(name, values);
            return new AnnotationInfoVisitor(values);
        }

        @SneakyThrows
        @Override
        public void visitEnum(String name, String descriptor, String value) {
            Class<?> enumClass = getClassByDescriptor(descriptor);
            for (Object enumValue : enumClass.getEnumConstants()) {
                if (enumValue.toString().equals(value)) {
                    if (values != null) {
                        values.add(enumValue);
                    }
                    if (annotationInfoBuilder != null) {
                        annotationInfoBuilder.annotationValue(name, enumValue);
                    }
                    break;
                }
            }
        }

        @Override
        public void visitEnd() {
            if (annotationInfoBuilder != null) {
                annotationInfo = annotationInfoBuilder.build();
            }
        }
    }
}
