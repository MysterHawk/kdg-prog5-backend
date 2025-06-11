package be.kdg.prog5.hcs.domain.enums;

import lombok.Getter;

import java.util.Arrays;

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

    private final String value;

    /**
     * @param value The string representation of the gender.
     */
    Gender(final String value) {
        this.value = value;
    }

    /**
     *  Converts a string to a Gender.
     *
     * @param value The string to convert to a Gender.
     * @return The Gender corresponding to the given string.
     */
    public static Gender fromValue(final String value) {
        for (final Gender gender : Gender.values()) {
            if (gender.value.equalsIgnoreCase(value)) {
                return gender;
            }
        }

        // Default to OTHER if the value does not match any known gender
        return Gender.OTHER;
    }

}