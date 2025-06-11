package be.kdg.prog5.hcs.service;

import be.kdg.prog5.hcs.domain.enums.UserRole;
import be.kdg.prog5.hcs.security.CustomUser;
import be.kdg.prog5.hcs.domain.Patient;
import be.kdg.prog5.hcs.domain.exception.ConflictException;
import be.kdg.prog5.hcs.domain.exception.NotFoundException;
import be.kdg.prog5.hcs.repository.PatientRepository;
import be.kdg.prog5.hcs.security.UserService;
import be.kdg.prog5.hcs.utils.UpdateUtils;
import jakarta.validation.constraints.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Service class for managing patients.
 */
@Service
@Validated
public class PatientService {
    private final Logger LOGGER = LoggerFactory.getLogger(PatientService.class);
    private final PatientRepository patientRepository;
    private final UserService userService;

    /**
     * @param patientRepository The repository for accessing patient data.
     * @param userService The service for managing users.
     */
    public PatientService(final PatientRepository patientRepository, final UserService userService) {
        this.patientRepository = patientRepository;
        this.userService = userService;
    }

    /**
     * Gets a patient by their email.
     *
     * @param email The email of the patient to retrieve.
     * @return The patient with the given email.
     */
    private Optional<Patient> getPatientByEmail(@NotNull final String email){
        return this.patientRepository.findByEmail(email);
    }

    /**
     * Gets all patients.
     *
     * @param role - The role of the user requesting the patients.
     * @param patientId - The id of the patient requesting the patients.
     * @return A list of all patients.
     */
    public List<Patient> getAllPatients(@NotNull final UserRole role, final Integer patientId){
        this.LOGGER.info("Getting all patients");

        final List<Patient> allPatients = this.getPatientsByRole(role, patientId);

        this.LOGGER.info("Found {} patients", allPatients.size());
        this.LOGGER.debug("Found {} patients", allPatients);
        return allPatients;
    }

    /**
     * Gets all patients by role.
     *
     * @param role - The role of the user requesting the patients.
     * @param patientId - The id of the patient requesting the patients.
     * @return A list of all patients.
     * @throws NotFoundException - If the patient is not found.
     * @throws IllegalArgumentException - If the role is not implemented.
     */
    private List<Patient> getPatientsByRole(@NotNull final UserRole role, final Integer patientId) throws NotFoundException, IllegalArgumentException {
        if (role.isAdmin() || role.isDoctor()) {
            // if you are a doctor or admin, return all patients
            return this.patientRepository.findAll();
        } else if (role.isPatient()) {
            if (patientId == null) {
                throw new IllegalArgumentException("Patient id cannot be null");
            }
            // if you are a patient, only return yourself as a result for privacy of others
            return List.of(this.patientRepository.findById(patientId)
                    .orElseThrow(() -> NotFoundException.forPatient(patientId)));
        } else {
            throw new IllegalArgumentException("Other roles still not implemented in getAllPatients");
        }
    }

    /**
     * Gets a patient by id.
     *
     * @param id - The id of the patient to get.
     * @param role - The role of the user requesting the patient.
     * @return The patient with the given id.
     */
    public Patient getPatientById(@NotNull final Integer id, @NotNull final UserRole role){
        this.LOGGER.info("Getting patient with id {}", id);
        final Patient patient = this.getPatientByRole(id, role);
        this.LOGGER.debug("Found patient {}", patient);
        return patient;
    }

    /**
     * Gets a patient by id with the given role.
     *
     * @param id - The id of the patient to get.
     * @param role - The role of the user requesting the patient.
     * @return The patient with the given id.
     * @throws NotFoundException - If the patient with the given id does not exist.
     * @throws IllegalArgumentException - If the role is not implemented.
     */
    private Patient getPatientByRole(@NotNull final Integer id, @NotNull final UserRole role) throws NotFoundException, IllegalArgumentException {
        if (role.isPatient() || role.isDoctor() || role.isAdmin()) {
            return this.patientRepository.findById(id).orElseThrow(() -> NotFoundException.forPatient(id));
        } else {
            throw new IllegalArgumentException("Other roles still not implemented in getPatientById");
        }
    }

    /**
     * Checks if the email is already in use (for a new patient).
     *
     * @param email - The email of the patient to get.
     * @throws ConflictException - If the email is already in use.
     */
    private void checkEmailConflictNewPatient(@NotNull final String email) throws ConflictException {
        this.getPatientByEmail(email).ifPresent(p -> {
            throw ConflictException.forPatientEmail(email);
        });
    }

    /**
     * Creates a new patient.
     *
     * @param newPatient - The patient to create.
     * @return The created patient.
     * @throws ConflictException - If the email is already in use.
     */
    public Patient createPatient(@NotNull final Patient newPatient) throws ConflictException {
        this.LOGGER.info("Saving patient {}", newPatient);

        // Check if the email is already in use in case throw an error
        this.checkEmailConflictNewPatient(newPatient.getEmail());

        return this.patientRepository.save(newPatient);
    }

    /**
     * Checks if the email is already in use (for an existing patient).
     *
     * @param id - The id of the patient to check.
     * @param email - The email of the patient to check.
     * @throws ConflictException - If the email is already in use.
     */
    private void checkEmailConflictExistingPatient(@NotNull final Integer id, @NotNull final String email) throws ConflictException {
        // Check if the email is already in use in case throw an error
        this.getPatientByEmail(email).ifPresent(p -> {
            if (!p.getId().equals(id)) {
                throw ConflictException.forPatientEmail(email);
            }
        });
    }

    /**
     * Updates a patient.
     *
     * @param oldPatient - The patient to update.
     * @param updatedPatient - The patient with the new data.
     */
    // update a patient using a patch method
    public void updatePatient(@NotNull final Patient oldPatient, @NotNull final Patient updatedPatient){
        this.LOGGER.info("Updating patient with id {}", oldPatient.getId());

        // Check if the email is already in use in case throw an error
        this.checkEmailConflictExistingPatient(oldPatient.getId(), updatedPatient.getEmail());

        // compare the new patient with the old patient and update the fields that are different
        UpdateUtils.updateIfChanged(oldPatient::getName, oldPatient::setName, updatedPatient.getName());
        UpdateUtils.updateIfChanged(oldPatient::getSurname, oldPatient::setSurname, updatedPatient.getSurname());
        UpdateUtils.updateIfChanged(oldPatient::getGender, oldPatient::setGender, updatedPatient.getGender());
        UpdateUtils.updateIfChanged(oldPatient::getBirthDate, oldPatient::setBirthDate, updatedPatient.getBirthDate());
        UpdateUtils.updateIfChanged(oldPatient::getEmail, oldPatient::setEmail, updatedPatient.getEmail());

        this.patientRepository.save(oldPatient);

    }

    /**
     * Deletes a patient.
     *
     * @param patient - The patient to delete.
     */
    public void deletePatient(@NotNull final Patient patient) {
        this.LOGGER.info("Deleting patient {}", patient);

        // Delete the associated user if it exists
        this.userService.deletePatient(patient);

        this.patientRepository.delete(patient);
    }
}
