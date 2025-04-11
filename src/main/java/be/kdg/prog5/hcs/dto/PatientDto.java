package be.kdg.prog5.hcs.dto;

import be.kdg.prog5.hcs.domain.enums.Gender;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PatientDto {
    private Integer id;
    @NotBlank(message = "Name is mandatory")
    private String name;
    @NotBlank(message = "Surname is mandatory")
    private String surname;
    @NotBlank(message = "Email is mandatory")
    private String email;
    @NotBlank(message = "Gender is mandatory")
    private Gender gender;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date birthDate;
}
