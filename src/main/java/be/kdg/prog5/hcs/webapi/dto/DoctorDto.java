package be.kdg.prog5.hcs.webapi.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Doctor dto used for representing a doctor in the response of the web API.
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
    private String name;
    /**
     * Doctor's surname.
     */
    private String surname;
    /**
     * Doctor's email address.
     */
    private String email;
    /**
     * Gender of the doctor.
     */
    private String gender;
    /**
     * Doctor's birthdate in the format yyyy-MM-dd.
     */
    private String birthDate;
}
