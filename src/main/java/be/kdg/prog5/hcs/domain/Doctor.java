package be.kdg.prog5.hcs.domain;

import be.kdg.prog5.hcs.domain.enums.Gender;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.Date;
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
public class Doctor{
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

  @OneToMany(mappedBy = "doctor", fetch = FetchType.LAZY, cascade = CascadeType.REMOVE)
  @JsonIgnore
  private List<Appointment> appointments;
}
