package be.kdg.prog5.hcs.webapi.dto;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * A DTO for validation errors.
 */
@Data
@NoArgsConstructor
public class ValidationErrorDto {
    /**
     * A map containing field names as keys and error messages as values.
     */
    private final Map<String, String> errors = new ConcurrentHashMap<>();

    /**
     * Adds an error message for a specific field.
     * @param field   the field that has the error
     * @param message the error message for the field
     */
    public void addError(final String field, final String message) {
        this.errors.put(field, message);
    }
}
