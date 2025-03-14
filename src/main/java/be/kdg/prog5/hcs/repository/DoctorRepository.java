package be.kdg.prog5.hcs.repository;

import be.kdg.prog5.hcs.domain.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DoctorRepository extends JpaRepository<Doctor, Integer> {
}
