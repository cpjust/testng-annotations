package io.github.cpjust.testng_annotations.listeners.annotation_transformers;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.function.Predicate;

/**
 * Provides helpers for finding matching annotations on classes and methods.
 */
interface IAnnotationFinder {
    /**
     * Finds the first class-level annotation matching the provided predicate.
     *
     * @param clazz The class to inspect.
     * @param annotationType The annotation type to find.
     * @param matcher The predicate that determines whether an annotation matches.
     * @param <A> The annotation type.
     * @return The first matching annotation, or null if none match.
     */
    default <A extends Annotation> A findMatchingAnnotation(
            Class<?> clazz, Class<A> annotationType, Predicate<A> matcher) {
        if (clazz == null) {
            return null;
        }

        return Arrays.stream(clazz.getAnnotationsByType(annotationType))
                .filter(matcher)
                .findFirst()
                .orElse(null);
    }

    /**
     * Finds the first method-level annotation matching the provided predicate.
     *
     * @param method The method to inspect.
     * @param annotationType The annotation type to find.
     * @param matcher The predicate that determines whether an annotation matches.
     * @param <A> The annotation type.
     * @return The first matching annotation, or null if none match.
     */
    default <A extends Annotation> A findMatchingAnnotation(
            Method method, Class<A> annotationType, Predicate<A> matcher) {
        if (method == null) {
            return null;
        }

        return Arrays.stream(method.getAnnotationsByType(annotationType))
                .filter(matcher)
                .findFirst()
                .orElse(null);
    }
}
