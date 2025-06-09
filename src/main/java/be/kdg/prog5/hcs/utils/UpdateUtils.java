package be.kdg.prog5.hcs.utils;

import jakarta.validation.constraints.NotNull;

import java.util.function.Consumer;
import java.util.function.Supplier;

public final class UpdateUtils {
    private UpdateUtils() {
        // private constructor to prevent instantiation
    }

    public static <T> void updateIfChanged(@NotNull final Supplier<T> getter,
                                           @NotNull final Consumer<T> setter,
                                           @NotNull final T newValue) {
        if (newValue != null && !newValue.equals(getter.get())) {
            setter.accept(newValue);
        }
    }
}
