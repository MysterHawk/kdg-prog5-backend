package be.kdg.prog5.hcs.domain;

import be.kdg.prog5.hcs.domain.enums.PrescriptionType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * The Prescription class represents a prescription entity in the system.
 */
@Entity
@Getter
@Setter
@Table(name = "prescription")
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = {"id", "name", "quantity", "description", "prescriptionType"})
public class Prescription {
    /**
     * The unique identifier for the prescription.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @SuppressWarnings("PMD.ShortVariable")
    private Integer id;
    /**
     * The name of the prescription.
     */
    @Column(name = "name")
    private String name;
    /**
     * The quantity of the prescription.
     */
    @Column(name = "quantity")
    private int quantity;
    /**
     * The description of the prescription.
     */
    @Column(name = "description")
    private String description;
    /**
     * The type of the prescription, which can be one of the predefined types.
     */
    @Enumerated(EnumType.STRING)
    private PrescriptionType prescriptionType;

    /**
     * The appointment associated with the prescription.
     */
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.REFRESH})
    @JoinColumn(name = "appointment_id")
    @JsonIgnore
    private Appointment appointment;

    /**
     * Get the doctorId from the associated appointment connected to this prescription.
     *
     * @return the ID of the doctor associated with this prescription
     */
    public Integer getDoctorId() {
        return this.appointment.getDoctor().getId();
    }

    /**
     * Get the patientId from the associated appointment
     * connected to this prescription.
     *
     * @return the ID of the patient associated with this prescription
     */
    public Integer getPatientId() {
        return this.appointment.getPatient().getId();
    }
}
