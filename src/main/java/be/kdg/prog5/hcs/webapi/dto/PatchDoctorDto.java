package be.kdg.prog5.hcs.webapi.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Doctor DTO for patching a doctor.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PatchDoctorDto {
    /**
     * Doctor's first name.
     */
    @Pattern(regexp = "^\\s*\\S.*$", message = "Name must not be blank")
    private String name;
    /**
     * Doctor's surname.
     */
    @Pattern(regexp = "^\\s*\\S.*$", message = "Surname must not be blank")
    private String surname;
    /**
     * Doctor's email address.
     */
    @Email(message = "Email should be valid")
    private String email;
    /**
     * Gender of the doctor.
     */
    @Pattern(regexp = "^(MALE|FEMALE|OTHER)$", message = "Gender must be MALE, FEMALE or OTHER")
    private String gender;
    /**
     * Doctor's birthdate in the format yyyy-MM-dd.
     */
    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "Birth date must be in format yyyy-MM-dd")
    private String birthDate;
}
