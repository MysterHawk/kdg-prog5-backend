package be.kdg.prog5.hcs.domain;

import java.time.LocalDateTime;
import java.util.List;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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
@SuppressWarnings({"PMD.CommentSize", "PMD.ShortVariable"})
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
    /**
     * The unique identifier for the appointment.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * The doctor associated with the appointment.
     */
    @ManyToOne
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;

    /**
     * The patient associated with the appointment.
     */
    @ManyToOne
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    /**
     * The date and time of the appointment.
     */
    @Column(name = "date_appointment", nullable = false)
    private LocalDateTime dateAppointment;

    /**
     * The list of prescriptions associated with the appointment.
     */
    @OneToMany(mappedBy = "appointment", fetch = FetchType.LAZY, cascade = {CascadeType.MERGE, CascadeType.REFRESH, CascadeType.REMOVE})
    private List<Prescription> prescriptions;

    /**
     * The location where the appointment takes place.
     */
    @Column(name = "location")
    private String location;
}
