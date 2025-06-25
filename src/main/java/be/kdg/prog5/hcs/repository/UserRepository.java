package be.kdg.prog5.hcs.repository;

import java.util.Optional;
import be.kdg.prog5.hcs.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


/**
 * UserRepository is a repository for the User entity.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Integer> {
    /**
     * Finds a user by their username.
     *
     * @param username the username of the user
     * @return the optional user with the given username
     */
    Optional<User> findByUsername(String username);

    /**
     * Finds a user by their id.
     *
     * @param doctorId the id of the doctor
     * @return the optional user with the given doctor id
     */
    Optional<User> findByDoctorId(Integer doctorId);

    /**
     * Finds a user by their patient id.
     *
     * @param patId the id of the patient
     * @return the optional user with the given patient id
     */
    Optional<User> findByPatientId(Integer patId);

    /**
     * Finds a user by their patient email.
     *
     * @param patientEmail the email of the patient
     * @return the optional user with the given patient email
     */
    Optional<User> findByPatientEmail(String patientEmail);

    /**
     * Finds a user by their doctor email.
     *
     * @param doctorEmail the email of the doctor
     * @return the optional user with the given doctor email
     */
    Optional<User> findByDoctorEmail(String doctorEmail);
}
