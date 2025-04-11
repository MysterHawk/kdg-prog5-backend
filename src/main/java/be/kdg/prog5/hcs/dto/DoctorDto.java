package be.kdg.prog5.hcs.dto;

import be.kdg.prog5.hcs.domain.enums.Gender;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter
public class DoctorDto {
    private Integer id;
    private String name;
    private String surname;
    private String email;
    private Gender gender;
    private Date birthDate;
}
