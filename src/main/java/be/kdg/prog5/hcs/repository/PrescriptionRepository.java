package be.kdg.prog5.hcs.repository;

import be.kdg.prog5.hcs.domain.Appointment;
import be.kdg.prog5.hcs.domain.Prescription;
import be.kdg.prog5.hcs.domain.enums.PrescriptionType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PrescriptionRepository extends JpaRepository<Prescription, Integer> {

    Optional<Prescription> findByAppointmentAndPrescriptionTypeAndQuantityAndNameAndDescription(
            Appointment appointment,
            PrescriptionType prescriptionType,
            int quantity,
            String name,
            String description
    );

    List<Prescription> findByAppointment(Appointment appointment);
}
