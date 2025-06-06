package be.kdg.prog5.hcs.domain.enums;

import lombok.Getter;

import java.util.Arrays;

@Getter
public enum Gender {
    MALE("MALE"),
    FEMALE("FEMALE"),
    OTHER("OTHER");

    private final String value;

    Gender(final String value) {
        this.value = value;
    }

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