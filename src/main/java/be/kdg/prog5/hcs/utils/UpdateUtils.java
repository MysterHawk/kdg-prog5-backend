package be.kdg.prog5.hcs.utils;

import jakarta.validation.constraints.NotNull;

import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Utility class for updating objects.
 */
@SuppressWarnings("PMD.CommentSize")
public final class UpdateUtils {
    private UpdateUtils() {
        // private constructor to prevent instantiation
    }

    /**
     * Helper method to update a field if the new value is not null and not equal to the current value.
     *
     * @param getter   the getter method of the field to update
     * @param setter   the setter method of the field to update
     * @param newValue the new value to set
     * @param <T>      the type of the field
     */
    public static <T> void updateIfChanged(@NotNull final Supplier<T> getter,
                                           @NotNull final Consumer<T> setter,
                                           final T newValue) {
        if (newValue != null && !newValue.equals(getter.get())) {
            setter.accept(newValue);
        }
    }
}
