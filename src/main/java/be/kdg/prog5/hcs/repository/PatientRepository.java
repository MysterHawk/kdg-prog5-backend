package be.kdg.prog5.hcs.repository;

import be.kdg.prog5.hcs.domain.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * PatientRepository is the JPA repository for the Patient entity.
 */
@Repository
public interface PatientRepository extends JpaRepository<Patient, Integer> {
    /**
     * @param email the email of the patient
     * @return the optional of the patient with the given email
     */
    Optional<Patient> findByEmail(String email);
}
