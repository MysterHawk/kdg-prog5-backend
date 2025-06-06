package be.kdg.prog5.hcs.security;

import be.kdg.prog5.hcs.domain.Doctor;
import be.kdg.prog5.hcs.domain.Patient;
import be.kdg.prog5.hcs.domain.User;
import be.kdg.prog5.hcs.domain.enums.Gender;
import be.kdg.prog5.hcs.domain.enums.UserRole;
import be.kdg.prog5.hcs.domain.exception.ConflictException;
import be.kdg.prog5.hcs.repository.DoctorRepository;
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
    private final DoctorRepository doctorRepository;

    public UserService(final UserRepository userRepository, final PatientRepository patientRepository, final DoctorRepository doctorRepository) {
        this.userRepository = userRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
    }

    public User createNewUser(final String username,
                              final String password,
                              final String email,
                              final String name,
                              final String surname,
                              final Gender gender,
                              final LocalDate birth_date,
                              final UserRole role) throws ConflictException, IllegalArgumentException {
        this.LOGGER.info("Creating new user with username: {}", username);

        // Check if the username already exists in case throws an exception
        this.checkForUsernameUniqueness(username);
        // Check if the email already exists in case throws an exception
        this.validateEmailUniqueness(email, role);

        // these variables can change
        Doctor doctor = null;
        Patient patient = null;

        switch (role) {
            case PATIENT -> patient = this.createPatient(name, surname, email, gender, birth_date);
            case DOCTOR -> doctor = this.createDoctor(name, surname, email, gender, birth_date);
            case ADMIN -> this.LOGGER.info("Creating new admin for user: {}", username);
            default -> throw new IllegalArgumentException("Unsupported role: " + role);
        }

        // save the user in the database
        return this.userRepository.save(
                new User(
                        null,
                        username,
                        this.passwordEncoder.encode(password),
                        role,
                        doctor,
                        patient
                )
        );

    }

    private Doctor createDoctor(final String name, final String surname, final String email, final Gender gender, final LocalDate birthDate) throws ConflictException {
        this.LOGGER.info("Creating new doctor with email: {}", email);
        return this.doctorRepository.save(new Doctor(null, name, surname, email, gender, birthDate, null));
    }

    private Patient createPatient(final String name, final String surname, final String email, final Gender gender, final LocalDate birthDate) throws ConflictException {
        this.LOGGER.info("Creating new patient with email: {}", email);
        return this.patientRepository.save(new Patient(null, name, surname, email, gender, birthDate, null));
    }

    private void checkForUsernameUniqueness(final String username) throws ConflictException {
        if (this.userRepository.findByUsername(username).isPresent()) {
            this.LOGGER.error("Username already exists: {}", username);
            throw ConflictException.forUser(username);
        }
    }

    private void validateEmailUniqueness(final String email, final UserRole role) throws ConflictException {
        switch (role) {
            case DOCTOR -> {
                if (this.doctorRepository.findByEmail(email).isPresent())
                    throw ConflictException.forDoctorEmail(email);
            }
            case PATIENT -> {
                if (this.patientRepository.findByEmail(email).isPresent())
                    throw ConflictException.forPatientEmail(email);
            }
            case ADMIN -> {
                // No uniqueness check needed for ADMIN
                this.LOGGER.info("No email uniqueness check needed for ADMIN role");
            }
            default -> throw new IllegalArgumentException("Unsupported role for email uniqueness check: " + role);
        }
    }

    public void deleteDoctor(final Doctor doctor) {
        this.LOGGER.info("Deleting doctor with ID from user repository: {}", doctor.getId());
        // I don't check for exceptions if not found because some doctors might not have an account
        this.userRepository.findByDoctorId(doctor.getId()).ifPresent(this.userRepository::delete);
    }

    public void deletePatient(final Patient patient) {
        this.LOGGER.info("Deleting patient with ID from user repository: {}", patient.getId());
        // I don't check for exceptions if not found because some patients might not have an account
        this.userRepository.findByPatientId(patient.getId()).ifPresent(this.userRepository::delete);
    }
}
