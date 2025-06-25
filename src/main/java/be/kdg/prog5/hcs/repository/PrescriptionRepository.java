package be.kdg.prog5.hcs.repository;

import java.util.List;
import java.util.Optional;
import be.kdg.prog5.hcs.domain.Appointment;
import be.kdg.prog5.hcs.domain.Prescription;
import be.kdg.prog5.hcs.domain.enums.PrescriptionType;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * PrescriptionRepository is the JPA repository for the Prescription entity.
 */
public interface PrescriptionRepository extends JpaRepository<Prescription, Integer> {

    /**
     * Finds a prescription by its appointment, type, quantity, name, and description.
     *
     * @param appointment      - the appointment to which the prescription belongs
     * @param prescriptionType - the type of the prescription
     * @param quantity         - the quantity of the prescription
     * @param name             - the name of the prescription
     * @param description      - the description of the prescription
     * @return an optional prescription
     */
    @SuppressWarnings("PMD.CommentSize")
    Optional<Prescription> findByAppointmentAndPrescriptionTypeAndQuantityAndNameAndDescription(
            Appointment appointment,
            PrescriptionType prescriptionType,
            int quantity,
            String name,
            String description
    );

    /**
     * Finds all prescriptions by the given appointment.
     *
     * @param appointment - the appointment to which the prescription belongs
     * @return a list of prescriptions
     */
    List<Prescription> findByAppointment(Appointment appointment);
}
