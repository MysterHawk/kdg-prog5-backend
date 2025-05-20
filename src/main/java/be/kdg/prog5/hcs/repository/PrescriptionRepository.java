package be.kdg.prog5.hcs.repository;

import be.kdg.prog5.hcs.domain.Prescription;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PrescriptionRepository extends JpaRepository<Prescription, Integer> {
}
