package be.kdg.prog5.hcs.domain;

import be.kdg.prog5.hcs.domain.enums.Gender;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.Date;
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
public class Patient{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(name = "name")
    private String name;
    @Column(name = "surname")
    private String surname;
    @Column(name = "email", unique = true)
    private String email;
    @Enumerated(EnumType.STRING)
    private Gender gender;
    @Column(name = "birthDate")
    private LocalDate birthDate;

    @OneToMany(mappedBy = "patient", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Appointment> appointments;
}
