package be.kdg.prog5.hcs.webapi.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Patient DTO to represent the patient data during the request (POST) and responses.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@SuppressWarnings("PMD.CommentSize")
public class PatientDto {
    /**
     * Unique identifier for the patient.
     */
    @SuppressWarnings("PMD.ShortVariable")
    private Integer id;
    /**
     * Name of the patient.
     */
    @NotBlank(message = "Name is mandatory")
    private String name;
    /**
     * Surname of the patient.
     */
    @NotBlank(message = "Surname is mandatory")
    private String surname;
    /**
     * Email address of the patient.
     */
    @NotBlank(message = "Email is mandatory")
    @Email(message = "Email should be valid")
    private String email;
    /**
     * Gender of the patient.
     */
    @NotBlank(message = "Gender is mandatory")
    @Pattern(regexp = "^(MALE|FEMALE|OTHER)$", message = "Gender must be MALE, FEMALE or OTHER")
    private String gender;
    /**
     * Birthdate of the patient in the format yyyy-MM-dd.
     */
    @NotBlank(message = "Birth date is mandatory")
    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "Birth date must be in format yyyy-MM-dd")
    private String birthDate;
}
