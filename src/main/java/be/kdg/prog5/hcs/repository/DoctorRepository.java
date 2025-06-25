package be.kdg.prog5.hcs.repository;

import java.util.Optional;
import be.kdg.prog5.hcs.domain.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 *  DoctorRepository is the JPA repository for the Doctor entity.
 */
@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Integer> {
    /**
     * Finds a doctor by their email.
     *
     * @param email the email of the doctor
     * @return the optional of the doctor with the given email
     */
    Optional<Doctor> findByEmail(String email);
}
