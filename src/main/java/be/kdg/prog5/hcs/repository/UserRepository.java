package be.kdg.prog5.hcs.repository;

import be.kdg.prog5.hcs.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import javax.print.Doc;
import java.util.Optional;


@Repository
public interface UserRepository extends JpaRepository<User, Integer> {
    Optional<User> findByUsername(String username);

    Optional<User> findByDoctorId(Integer doctorId);

    Optional<User> findByPatientId(Integer id);

    Optional<User> findByPatientEmail(String patientEmail);

    Optional<User> findByDoctorEmail(String doctorEmail);
}
