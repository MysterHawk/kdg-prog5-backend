package be.kdg.prog5.hcs.domain.enums;

import lombok.Getter;

/**
 * The Gender enum represents the gender of a person (Doctor/Patient).
 */
@Getter
public enum Gender {
    /**
     * The gender is male.
     */
    MALE("MALE"),

    /**
     * The gender is female.
     */
    FEMALE("FEMALE"),
    /**
     * The gender is other.
     */
    OTHER("OTHER");

    /**
     * The string representation.
     */
    private final String value;

    /**
     * Constructor
     *
     * @param genderValue The string representation of the gender.
     */
    Gender(final String genderValue) {
        this.value = genderValue;
    }

    /**
     * Converts a string to a Gender.
     *
     * @param value The string to convert to a Gender.
     * @return The Gender corresponding to the given string.
     */
    @SuppressWarnings("PMD.UnnecessaryFullyQualifiedName")
    public static Gender fromValue(final String value) {
        // Default to OTHER if the value does not match any known gender
        Gender result = Gender.OTHER;

        for (final Gender gender : Gender.values()) {
            if (gender.value.equalsIgnoreCase(value)) {
                result = gender;
            }
        }

        return result;
    }
}
