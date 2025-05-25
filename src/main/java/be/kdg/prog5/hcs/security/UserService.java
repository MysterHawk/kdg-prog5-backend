package be.kdg.prog5.hcs.security;

import be.kdg.prog5.hcs.domain.Doctor;
import be.kdg.prog5.hcs.domain.Patient;
import be.kdg.prog5.hcs.domain.User;
import be.kdg.prog5.hcs.domain.enums.Gender;
import be.kdg.prog5.hcs.domain.enums.UserRole;
import be.kdg.prog5.hcs.domain.exception.ConflictException;
import be.kdg.prog5.hcs.repository.PatientRepository;
import be.kdg.prog5.hcs.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class UserService {

    @Autowired
    private PasswordEncoder passwordEncoder;

    private final Logger LOGGER = LoggerFactory.getLogger(UserService.class);
    private final UserRepository userRepository;
    private final PatientRepository patientRepository;

    public UserService(UserRepository userRepository, PatientRepository patientRepository) {
        this.userRepository = userRepository;
        this.patientRepository = patientRepository;
    }

    public void createNewUser(final String username,
                              final String password,
                              final String email,
                              final String name,
                              final String surname,
                              final Gender gender,
                              final LocalDate birth_date) throws ConflictException {
        LOGGER.info("Creating new user with username: {}", username);

        // Check if the username already exists in case throws an exception
        if (userRepository.findByUsername(username).isPresent()) {
            LOGGER.error("Username already exists: {}", username);
            throw ConflictException.forUser(username);
        }

        // by default, the role is PATIENT, so we need to create a new patient and link it to the user
        LOGGER.info("Creating new patient for user: {}", username);

        // Check if the email already exists in case throws an exception
        if (patientRepository.findByEmail(email).isPresent()) {
            LOGGER.error("Email already exists: {}", email);
            throw ConflictException.forPatientEmail(email);
        }

        // create a new empty patient, later on the data will be filled by the user
        Patient patient = patientRepository.save(
                new Patient(null, name, surname, email, gender, birth_date, null)
        );

        userRepository.save(new User(null, username, passwordEncoder.encode(password), UserRole.PATIENT, null, patient));
    }

    public void deleteDoctor(final Doctor doctor){
        LOGGER.info("Deleting doctor with ID from user repository: {}", doctor.getId());
        // I don't check for exceptions if not found because some doctors might not have an account
        userRepository.findByDoctorId(doctor.getId()).ifPresent(userRepository::delete);
    }

    public void deletePatient(final Patient patient){
        LOGGER.info("Deleting patient with ID from user repository: {}", patient.getId());
        // I don't check for exceptions if not found because some patients might not have an account
        userRepository.findByPatientId(patient.getId()).ifPresent(userRepository::delete);
    }
}
