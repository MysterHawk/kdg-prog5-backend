package be.kdg.prog5.hcs.security;

import java.time.LocalDate;
import be.kdg.prog5.hcs.controller.viewmodel.NewUserViewModel;
import be.kdg.prog5.hcs.domain.Doctor;
import be.kdg.prog5.hcs.domain.Patient;
import be.kdg.prog5.hcs.domain.User;
import be.kdg.prog5.hcs.domain.enums.Gender;
import be.kdg.prog5.hcs.domain.enums.UserRole;
import be.kdg.prog5.hcs.domain.exception.ConflictException;
import be.kdg.prog5.hcs.repository.DoctorRepository;
import be.kdg.prog5.hcs.repository.PatientRepository;
import be.kdg.prog5.hcs.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * This class is used to create new users.
 */
@Service
@AllArgsConstructor
@SuppressWarnings("PMD.CommentSize")
public class UserService {

    /**
     * * PasswordEncoder is used to encode the password of the user.
     */
    private PasswordEncoder passwordEncoder;
    /**
     * Logger for the UserService.
     */
    private final Logger logger = LoggerFactory.getLogger(UserService.class);
    /**
     * * UserRepository is used to access the user data in the database.
     */
    private final UserRepository userRepository;
    /**
     * * PatientRepository is used to access the patient data in the database.
     */
    private final PatientRepository patientRepository;
    /**
     * * DoctorRepository is used to access the doctor data in the database.
     */
    private final DoctorRepository doctorRepository;

    /**
     * Function to create a new user based on the provided NewUserViewModel and role.
     *
     * @param newUserViewModel - the user view model to use
     * @param role             - the role of the user to create (DOCTOR, PATIENT, ADMIN)
     * @return the created user
     */
    public User createNewUser(final NewUserViewModel newUserViewModel, final UserRole role) {
        this.logger.info("Creating new user with username: {}", newUserViewModel.getUsername());

        final String username = newUserViewModel.getUsername();
        final String password = newUserViewModel.getPassword();
        final String email = newUserViewModel.getEmail();
        final String name = newUserViewModel.getName();
        final String surname = newUserViewModel.getSurname();
        final Gender gender = Gender.fromValue(newUserViewModel.getGender());
        final LocalDate birthDate = LocalDate.parse(newUserViewModel.getBirthDate());

        // Check if the username already exists in case throws an exception
        this.checkForUsernameUniqueness(username);
        // Check if the email already exists in case throws an exception
        this.validateEmailUniqueness(email, role);

        // these variables can change
        Doctor doctor = null;
        Patient patient = null;

        switch (role) {
            case PATIENT -> patient = this.createPatient(name, surname, email, gender, birthDate);
            case DOCTOR -> doctor = this.createDoctor(name, surname, email, gender, birthDate);
            case ADMIN -> this.logger.info("Creating new admin for user: {}", username);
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
     * Function to create a new doctor entity and save it in the database.
     *
     * @param name      - the name of the doctor
     * @param surname   - the surname of the doctor
     * @param email     - the email of the doctor
     * @param gender    - the gender of the doctor
     * @param birthDate - the birthdate of the doctor
     * @return the created doctor
     * @throws ConflictException if the email already exists for a doctor
     */
    private Doctor createDoctor(final String name, final String surname, final String email, final Gender gender, final LocalDate birthDate) {
        this.logger.info("Creating new doctor with email: {}", email);
        return this.doctorRepository.save(new Doctor(null, name, surname, email, gender, birthDate, null));
    }

    /**
     * Function to create a new patient entity and save it in the database.
     *
     * @param name      - the name of the patient
     * @param surname   - the surname of the patient
     * @param email     - the email of the patient
     * @param gender    - the gender of the patient
     * @param birthDate - the birthdate of the patient
     * @return the created patient
     * @throws ConflictException if the email already exists for a patient
     */
    private Patient createPatient(final String name, final String surname, final String email, final Gender gender, final LocalDate birthDate) {
        this.logger.info("Creating new patient with email: {}", email);
        return this.patientRepository.save(new Patient(null, name, surname, email, gender, birthDate, null));
    }

    /**
     * Function to check if the username is unique.
     *
     * @param username - the username of the user
     * @throws ConflictException if the username already exists for a user
     */
    private void checkForUsernameUniqueness(final String username) {
        if (this.userRepository.findByUsername(username).isPresent()) {
            this.logger.error("Username already exists: {}", username);
            throw ConflictException.forUser(username);
        }
    }

    /**
     * Function to check if the email is unique for the specified role.
     *
     * @param email - the email to check for uniqueness
     * @param role  - the role of the user (DOCTOR or PATIENT)
     * @throws ConflictException if the email already exists for a user with the specified role
     */
    @SuppressWarnings("java:S6916")
    private void validateEmailUniqueness(final String email, final UserRole role) {
        switch (role) {
            case DOCTOR -> {
                if (this.doctorRepository.findByEmail(email).isPresent()) {
                    throw ConflictException.forDoctorEmail(email);
                }
            }
            case PATIENT -> {
                if (this.patientRepository.findByEmail(email).isPresent()) {
                    throw ConflictException.forPatientEmail(email);
                }
            }
            case ADMIN -> this.logger.info("No email uniqueness check needed for ADMIN role");
            default -> throw new IllegalArgumentException("Unsupported role for email uniqueness check: " + role);
        }
    }

    /**
     * Function to delete a doctor from the user repository.
     *
     * @param doctor the doctor to delete
     */
    public void deleteDoctor(final Doctor doctor) {
        this.logger.info("Deleting doctor with ID from user repository: {}", doctor.getId());
        // I don't check for exceptions if not found because some doctors might not have an account
        this.userRepository.findByDoctorId(doctor.getId()).ifPresent(this.userRepository::delete);
    }

    /**
     * Function to delete a patient from the user repository.
     *
     * @param patient the patient to delete
     */
    public void deletePatient(final Patient patient) {
        this.logger.info("Deleting patient with ID from user repository: {}", patient.getId());
        // I don't check for exceptions if not found because some patients might not have an account
        this.userRepository.findByPatientId(patient.getId()).ifPresent(this.userRepository::delete);
    }
}
