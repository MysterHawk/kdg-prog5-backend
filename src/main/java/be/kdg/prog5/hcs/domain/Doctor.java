package be.kdg.prog5.hcs.domain;

import be.kdg.prog5.hcs.domain.enums.Gender;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.List;

/**
 * The doctor class represents a doctor in the hospital.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = {"id", "name", "surname", "email", "gender", "birthDate"})
@Table(name = "doctors", indexes = {
        @Index(name = "idx_doctor_name", columnList = "name"),
        @Index(name = "idx_doctor_surname", columnList = "surname"),
        @Index(name = "idx_doctor_email", columnList = "email"),
        @Index(name = "idx_doctor_name_surname", columnList = "name, surname")
})
public class Doctor {
    /**
     * The unique identifier for the doctor.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @SuppressWarnings("PMD.ShortVariable")
    private Integer id;
    /**
     * The name of the doctor.
     */
    @Column(name = "name")
    private String name;
    /**
     * The surname of the doctor.
     */
    @Column(name = "surname")
    private String surname;
    /**
     * The email of the doctor.
     */
    @Column(name = "email", unique = true)
    private String email;
    /**
     * The gender of the doctor.
     */
    @Enumerated(EnumType.STRING)
    private Gender gender;
    /**
     * The birthdate of the doctor.
     */
    @Column(name = "birthDate")
    private LocalDate birthDate;

    /**
     * The list of appointments associated with the doctor.
     */
    @OneToMany(mappedBy = "doctor", fetch = FetchType.LAZY, cascade = CascadeType.REMOVE)
    @JsonIgnore
    private List<Appointment> appointments;
}
