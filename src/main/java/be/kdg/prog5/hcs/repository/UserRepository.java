package be.kdg.prog5.hcs.repository;

import be.kdg.prog5.hcs.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;


@Repository
public interface UserRepository extends JpaRepository<User, Integer> {
    Optional<User> findByUsername(String username);

    User findByDoctorId(Integer doctorId);
}
