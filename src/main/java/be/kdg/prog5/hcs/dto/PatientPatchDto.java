package be.kdg.prog5.hcs.dto;

import be.kdg.prog5.hcs.domain.enums.Gender;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PatientPatchDto {
    @Pattern(regexp = "^\\s*\\S.*$", message = "Name must not be blank")
    private String name;
    @Pattern(regexp = "^\\s*\\S.*$", message = "Name must not be blank")
    private String surname;

    @Email(message = "Email should be valid")
    private String email;

    @Pattern(regexp = "^\\s*\\S.*$", message = "Gender must not be blank")
    @Pattern(regexp = "^(MALE|FEMALE|OTHER)$", message = "Gender must be MALE, FEMALE or OTHER")
    private String gender;

    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "Birth date must be in format yyyy-MM-dd")
    private String birthDate;
}
