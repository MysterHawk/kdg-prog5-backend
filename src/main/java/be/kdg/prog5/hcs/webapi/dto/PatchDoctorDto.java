package be.kdg.prog5.hcs.webapi.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 *  Doctor DTO for patching a doctor
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PatchDoctorDto {
    @Pattern(regexp = "^\\s*\\S.*$", message = "Name must not be blank")
    private String name;
    @Pattern(regexp = "^\\s*\\S.*$", message = "Surname must not be blank")
    private String surname;
    @Email(message = "Email should be valid")
    private String email;
    @Pattern(regexp = "^(MALE|FEMALE|OTHER)$", message = "Gender must be MALE, FEMALE or OTHER")
    private String gender;
    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "Birth date must be in format yyyy-MM-dd")
    private String birthDate;
}
