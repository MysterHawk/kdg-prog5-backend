package be.kdg.prog5.hcs.domain;

import java.time.LocalDate;
import java.util.List;
import be.kdg.prog5.hcs.domain.enums.Gender;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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
