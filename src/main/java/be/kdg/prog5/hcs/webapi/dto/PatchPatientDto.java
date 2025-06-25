package be.kdg.prog5.hcs.webapi.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Patient DTO for patching a patient.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PatchPatientDto {
    /**
     * Patient's first name.
     */
    @Pattern(regexp = "^\\s*\\S.*$", message = "Name must not be blank")
    private String name;
    /**
     * Patient's surname.
     */
    @Pattern(regexp = "^\\s*\\S.*$", message = "Surname must not be blank")
    private String surname;
    /**
     * Patient's email address.
     */
    @Email(message = "Email should be valid")
    private String email;
    /**
     * Gender of the patient.
     */
    @Pattern(regexp = "^\\s*\\S.*$", message = "Gender must not be blank")
    @Pattern(regexp = "^(MALE|FEMALE|OTHER)$", message = "Gender must be MALE, FEMALE or OTHER")
    private String gender;
    /**
     * Patient's birthdate in the format yyyy-MM-dd.
     */
    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "Birth date must be in format yyyy-MM-dd")
    private String birthDate;
}
