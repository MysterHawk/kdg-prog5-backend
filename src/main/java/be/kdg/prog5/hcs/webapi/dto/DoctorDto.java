package be.kdg.prog5.hcs.webapi.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Doctor dto used for representing a doctor for the request (POST) and response.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DoctorDto {
    /**
     * Unique identifier for the doctor.
     */
    @SuppressWarnings("PMD.ShortVariable")
    private Integer id;
    /**
     * Doctor's first name.
     */
    @NotBlank(message = "Name is mandatory")
    private String name;
    /**
     * Doctor's surname.
     */
    @NotBlank(message = "Surname is mandatory")
    private String surname;
    /**
     * Doctor's email address.
     */
    @NotBlank(message = "Email is mandatory")
    @Email(message = "Email should be valid")
    private String email;
    /**
     * Gender of the doctor.
     */
    @NotBlank(message = "Gender is mandatory")
    @Pattern(regexp = "^(MALE|FEMALE|OTHER)$", message = "Gender must be MALE, FEMALE or OTHER")
    private String gender;
    /**
     * Doctor's birthdate in the format yyyy-MM-dd.
     */
    @NotNull(message = "Birthdate is mandatory")
    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "Birth date must be in format yyyy-MM-dd")
    private String birthDate;
}
