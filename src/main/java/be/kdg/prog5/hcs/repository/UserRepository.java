package be.kdg.prog5.hcs.repository;

import be.kdg.prog5.hcs.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import javax.print.Doc;
import java.util.Optional;


/**
 * UserRepository is a repository for the User entity.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Integer> {
    /**
     * @param username the username of the user
     * @return the optional user with the given username
     */
    Optional<User> findByUsername(String username);

    /**
     * @param doctorId the id of the doctor
     * @return the optional user with the given doctor id
     */
    Optional<User> findByDoctorId(Integer doctorId);

    /**
     * @param id the id of the patient
     * @return the optional user with the given patient id
     */
    Optional<User> findByPatientId(Integer id);

    /**
     * @param patientEmail the email of the patient
     * @return the optional user with the given patient email
     */
    Optional<User> findByPatientEmail(String patientEmail);

    /**
     * @param doctorEmail the email of the doctor
     * @return the optional user with the given doctor email
     */
    Optional<User> findByDoctorEmail(String doctorEmail);
}
