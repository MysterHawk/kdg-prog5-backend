package be.kdg.prog5.hcs.domain;

import jakarta.persistence.*;
import lombok.*;

import javax.print.Doc;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Represents an appointment in the system.
 * An appointment is a meeting between a doctor and a patient at a specific date and time.
 * It is associated with a location and can have multiple prescriptions.
 * The appointment is scheduled by a doctor and attended by a patient.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = {"id", "doctor", "patient", "dateAppointment", "location"})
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
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;

    @ManyToOne
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @Column(name = "date_appointment", nullable = false)
    private LocalDateTime dateAppointment;

    @OneToMany(mappedBy = "appointment", fetch = FetchType.LAZY, cascade = {CascadeType.MERGE, CascadeType.REFRESH, CascadeType.REMOVE})
    private List<Prescription> prescriptions;

    @Column(name = "location")
    private String location;
}
