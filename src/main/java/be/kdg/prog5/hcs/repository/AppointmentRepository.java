package be.kdg.prog5.hcs.repository;

import be.kdg.prog5.hcs.domain.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppointmentRepository extends JpaRepository<Appointment, Integer> {
}
