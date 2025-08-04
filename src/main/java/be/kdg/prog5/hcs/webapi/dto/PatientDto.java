package be.kdg.prog5.hcs.webapi.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Patient DTO to represent the patient data in the response of the web API.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PatientDto {
    /**
     * Unique identifier for the patient.
     */
    @SuppressWarnings("PMD.ShortVariable")
    private Integer id;
    /**
     * Name of the patient.
     */
    private String name;
    /**
     * Surname of the patient.
     */
    private String surname;
    /**
     * Email address of the patient.
     */
    private String email;
    /**
     * Gender of the patient.
     */
    private String gender;
    /**
     * Birthdate of the patient in the format yyyy-MM-dd.
     */
    private String birthDate;
}
