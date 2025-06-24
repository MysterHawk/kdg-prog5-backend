package be.kdg.prog5.hcs.domain;

import be.kdg.prog5.hcs.domain.enums.Gender;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.List;

/**
 * The patient class represents a patient in the hospital.
 */
@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "patients", indexes = {
        @Index(name = "idx_patient_name", columnList = "name"),
        @Index(name = "idx_patient_surname", columnList = "surname"),
        @Index(name = "idx_patient_email", columnList = "email"),
        @Index(name = "idx_patient_name_surname", columnList = "name, surname")
})
@EqualsAndHashCode(of = {"id", "name", "surname", "email", "gender", "birthDate"})
public class Patient {
    /**
     * The unique identifier for the patient.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @SuppressWarnings("PMD.ShortVariable")
    private Integer id;
    /**
     * The name of the patient.
     */
    @Column(name = "name")
    private String name;
    /**
     * The surname of the patient.
     */
    @Column(name = "surname")
    private String surname;
    /**
     * The email of the patient.
     */
    @Column(name = "email", unique = true)
    private String email;
    /**
     * The gender of the patient.
     */
    @Enumerated(EnumType.STRING)
    private Gender gender;
    /**
     * The birthdate of the patient.
     */
    @Column(name = "birthDate")
    private LocalDate birthDate;

    /**
     * The list of appointments associated with the patient.
     */
    @OneToMany(mappedBy = "patient", fetch = FetchType.LAZY, cascade = CascadeType.REMOVE)
    @JsonIgnore
    private List<Appointment> appointments;
}
