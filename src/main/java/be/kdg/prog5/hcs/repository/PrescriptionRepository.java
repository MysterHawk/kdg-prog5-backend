package be.kdg.prog5.hcs.repository;

import be.kdg.prog5.hcs.domain.Appointment;
import be.kdg.prog5.hcs.domain.Prescription;
import be.kdg.prog5.hcs.domain.enums.PrescriptionType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * PrescriptionRepository is the JPA repository for the Prescription entity.
 */
public interface PrescriptionRepository extends JpaRepository<Prescription, Integer> {

    /**
     * @param appointment      - the appointment to which the prescription belongs
     * @param prescriptionType - the type of the prescription
     * @param quantity         - the quantity of the prescription
     * @param name             - the name of the prescription
     * @param description      - the description of the prescription
     * @return an optional prescription
     */
    Optional<Prescription> findByAppointmentAndPrescriptionTypeAndQuantityAndNameAndDescription(
            Appointment appointment,
            PrescriptionType prescriptionType,
            int quantity,
            String name,
            String description
    );

    /**
     * @param appointment - the appointment to which the prescription belongs
     * @return a list of prescriptions
     */
    List<Prescription> findByAppointment(Appointment appointment);
}
