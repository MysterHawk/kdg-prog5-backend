package be.kdg.prog5.hcs.controller.viewmodel;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * ViewModel for creating a new user.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class NewUserViewModel {
    @NotBlank
    private String name;
    @NotBlank
    private String surname;
    @NotBlank(message = "Email is required")
    @Email(message = "Email should have a valid format")
    private String email;
    @NotBlank(message = "Gender is mandatory")
    @Pattern(regexp = "^(MALE|FEMALE|OTHER)$", message = "Gender must be MALE, FEMALE or OTHER")
    private String gender;
    @NotBlank(message = "Birth date is mandatory")
    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "Birth date must be in format yyyy-MM-dd")
    private String birthDate;
    @NotBlank(message = "Username is required")
    private String username;
    @NotBlank(message = "Password is required")
    private String password;
}
