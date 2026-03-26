package io.helidon.extensions.a2a.model;

import java.util.List;
import java.util.Objects;

final class A2AValidationSupport {
    private A2AValidationSupport() {
    }

    /** Validates the provided value. */
    static String requireNotBlank(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " must not be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value;
    }

    /** Executes the operation. */
    static <T> List<T> copyOf(List<T> values, String fieldName) {
        Objects.requireNonNull(values, fieldName + " must not be null");
        List<T> copy = List.copyOf(values);
        if (copy.isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be empty");
        }
        return copy;
    }

    /** Executes the operation. */
    static <T> List<T> copyOfAllowEmpty(List<T> values, String fieldName) {
        Objects.requireNonNull(values, fieldName + " must not be null");
        return List.copyOf(values);
    }
}
