package be.kdg.prog5.hcs.webapi.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 *  Patient DTO for patching a patient
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PatchPatientDto {
    @Pattern(regexp = "^\\s*\\S.*$", message = "Name must not be blank")
    private String name;
    @Pattern(regexp = "^\\s*\\S.*$", message = "Surname must not be blank")
    private String surname;

    @Email(message = "Email should be valid")
    private String email;

    @Pattern(regexp = "^\\s*\\S.*$", message = "Gender must not be blank")
    @Pattern(regexp = "^(MALE|FEMALE|OTHER)$", message = "Gender must be MALE, FEMALE or OTHER")
    private String gender;

    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "Birth date must be in format yyyy-MM-dd")
    private String birthDate;
}
