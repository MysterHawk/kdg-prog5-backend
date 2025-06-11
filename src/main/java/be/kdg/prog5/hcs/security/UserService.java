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

/**
 * This class is used to create new users.
 */
@Service
public class UserService {

    @Autowired
    private PasswordEncoder passwordEncoder;

    private final Logger LOGGER = LoggerFactory.getLogger(UserService.class);
    private final UserRepository userRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;

    /**
     * @param userRepository -- the repository for the users
     * @param patientRepository -- the repository for the patients
     * @param doctorRepository -- the repository for the doctors
     */
    public UserService(final UserRepository userRepository, final PatientRepository patientRepository, final DoctorRepository doctorRepository) {
        this.userRepository = userRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
    }

    /**
     * Function to create a new user.
     *
     * @param username -- the username of the user
     * @param password -- the password of the user
     * @param email -- the email of the user
     * @param name -- the name of the user
     * @param surname -- the surname of the user
     * @param gender -- the gender of the user
     * @param birth_date -- the birthdate of the user
     * @param role -- the role of the user
     * @return the created user
     * @throws ConflictException -- if the username or the email already exists
     * @throws IllegalArgumentException -- if the role is not valid
     */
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

    /**
     * Function to create a new doctor entity and save it in the database
     *
     * @param name - the name of the doctor
     * @param surname - the surname of the doctor
     * @param email - the email of the doctor
     * @param gender - the gender of the doctor
     * @param birthDate - the birthdate of the doctor
     * @return the created doctor
     * @throws ConflictException if the email already exists for a doctor
     */
    private Doctor createDoctor(final String name, final String surname, final String email, final Gender gender, final LocalDate birthDate) throws ConflictException {
        this.LOGGER.info("Creating new doctor with email: {}", email);
        return this.doctorRepository.save(new Doctor(null, name, surname, email, gender, birthDate, null));
    }

    /**
     * Function to create a new patient entity and save it in the database
     *
     * @param name - the name of the patient
     * @param surname - the surname of the patient
     * @param email - the email of the patient
     * @param gender - the gender of the patient
     * @param birthDate - the birthdate of the patient
     * @return the created patient
     * @throws ConflictException if the email already exists for a patient
     */
    private Patient createPatient(final String name, final String surname, final String email, final Gender gender, final LocalDate birthDate) throws ConflictException {
        this.LOGGER.info("Creating new patient with email: {}", email);
        return this.patientRepository.save(new Patient(null, name, surname, email, gender, birthDate, null));
    }

    /**
     * Function to check if the username is unique
     *
     * @param username - the username of the user
     * @throws ConflictException if the username already exists for a user
     */
    private void checkForUsernameUniqueness(final String username) throws ConflictException {
        if (this.userRepository.findByUsername(username).isPresent()) {
            this.LOGGER.error("Username already exists: {}", username);
            throw ConflictException.forUser(username);
        }
    }

    /**
     * Function to check if the email is unique for the specified role
     *
     * @param email - the email to check for uniqueness
     * @param role - the role of the user (DOCTOR or PATIENT)
     * @throws ConflictException if the email already exists for a user with the specified role
     */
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

    /**
     * Function to delete a doctor from the user repository
     *
     * @param doctor the doctor to delete
     */
    public void deleteDoctor(final Doctor doctor) {
        this.LOGGER.info("Deleting doctor with ID from user repository: {}", doctor.getId());
        // I don't check for exceptions if not found because some doctors might not have an account
        this.userRepository.findByDoctorId(doctor.getId()).ifPresent(this.userRepository::delete);
    }

    /**
     * Function to delete a patient from the user repository
     *
     * @param patient the patient to delete
     */
    public void deletePatient(final Patient patient) {
        this.LOGGER.info("Deleting patient with ID from user repository: {}", patient.getId());
        // I don't check for exceptions if not found because some patients might not have an account
        this.userRepository.findByPatientId(patient.getId()).ifPresent(this.userRepository::delete);
    }
}
