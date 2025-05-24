package be.kdg.prog5.hcs.domain;

import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.print.Doc;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(of = {"id", "doctor", "patient", "dateAppointment", "prescriptions", "location"})
@Table(name = "appointments", indexes = {
        @Index(name = "idx_appointment_date", columnList = "date_appointment"),
        @Index(name = "idx_appointment_location", columnList = "location"),
        @Index(name = "idx_appointment_doctor", columnList = "doctor_id"),
        @Index(name = "idx_appointment_patient", columnList = "patient_id"),
        @Index(name = "idx_appointment_date_doctor", columnList = "date_appointment, doctor_id"),
        @Index(name = "idx_appointment_date_patient", columnList = "date_appointment, patient_id")
})
public class Appointment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "doctor_id")
    private Doctor doctor;

    @ManyToOne
    @JoinColumn(name = "patient_id")
    private Patient patient;

    @Column(name = "date_appointment")
    private LocalDateTime dateAppointment;

    @OneToMany(mappedBy = "appointment", fetch = FetchType.LAZY, cascade = {CascadeType.MERGE, CascadeType.REFRESH, CascadeType.REMOVE})
    private List<Prescription> prescriptions;

    @Column(name = "location")
    private String location;
}
