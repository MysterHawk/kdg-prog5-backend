package be.kdg.prog5.hcs.service;

import java.util.List;
import java.util.Optional;
import be.kdg.prog5.hcs.domain.Patient;
import be.kdg.prog5.hcs.domain.enums.UserRole;
import be.kdg.prog5.hcs.domain.exception.ConflictException;
import be.kdg.prog5.hcs.domain.exception.NotFoundException;
import be.kdg.prog5.hcs.repository.PatientRepository;
import be.kdg.prog5.hcs.security.UserService;
import be.kdg.prog5.hcs.utils.UpdateUtils;
import be.kdg.prog5.hcs.webapi.dto.NewPatientDto;
import be.kdg.prog5.hcs.webapi.dto.PatchPatientDto;
import be.kdg.prog5.hcs.webapi.dto.PatientDto;
import be.kdg.prog5.hcs.webapi.dto.mapper.PatientMapper;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

/**
 * Service class for managing patients.
 */
@Service
@Validated
@AllArgsConstructor
@SuppressWarnings("PMD.CommentSize")
public class PatientService {
    /**
     * Logger for the PatientService.
     */
    private final Logger logger = LoggerFactory.getLogger(PatientService.class);
    /**
     * Repository for accessing patient data.
     */
    private final PatientRepository patRepo;

    /**
     * * Mapper for converting between Patient and PatientDto.
     */
    private final PatientMapper patMapper;

    /**
     * Service for managing users, used to handle patient-related user accounts.
     */
    private final UserService userService;

    /**
     * Gets a patient by their email.
     *
     * @param email The email of the patient to retrieve.
     * @return The patient with the given email.
     */
    private Optional<Patient> getPatientByEmail(@NotNull final String email) {
        return this.patRepo.findByEmail(email);
    }

    /**
     * Gets all patients dto.
     *
     * @param role      - The role of the user requesting the patients.
     * @param patientId - The id of the patient requesting the patients.
     * @return A list of all patients.
     */
    public List<PatientDto> getAllPatients(@NotNull final UserRole role, final Integer patientId) {
        this.logger.info("Getting all patients");

        final List<PatientDto> allPatients = this.getPatientsByRole(role, patientId)
                .stream()
                .map(this.patMapper::toPatientDto)
                .toList();

        this.logger.info("Found {} patients", allPatients.size());
        this.logger.debug("Found {} patients", allPatients);
        return allPatients;
    }

    /**
     * Gets all patients entities.
     *
     * @param role      - The role of the user requesting the patients.
     * @param patientId - The id of the patient requesting the patients.
     * @return A list of all patients.
     */
    public List<Patient> getAllPatientsEntities(@NotNull final UserRole role, final Integer patientId) {
        return this.getPatientsByRole(role, patientId);
    }

    /**
     * Gets all patients by role.
     *
     * @param role      - The role of the user requesting the patients.
     * @param patientId - The id of the patient requesting the patients.
     * @return A list of all patients.
     * @throws NotFoundException        - If the patient is not found.
     * @throws IllegalArgumentException - If the role is not implemented.
     */
    private List<Patient> getPatientsByRole(@NotNull final UserRole role, final Integer patientId) {
        final List<Patient> patients;
        if (role.isAdmin() || role.isDoctor()) {
            // if you are a doctor or admin, return all patients
            patients = this.patRepo.findAll();
        } else if (role.isPatient()) {
            if (patientId == null) {
                throw new IllegalArgumentException("Patient id cannot be null");
            }
            // if you are a patient, only return yourself as a result for privacy of others
            patients = List.of(this.patRepo.findById(patientId)
                    .orElseThrow(() -> NotFoundException.forPatient(patientId)));
        } else {
            throw new IllegalArgumentException("Other roles still not implemented in getAllPatients");
        }
        return patients;
    }

    /**
     * Gets a patient dto by id.
     *
     * @param patId - The id of the patient to get.
     * @param role  - The role of the user requesting the patient.
     * @return The patient with the given id.
     */
    public PatientDto getPatientById(@NotNull final Integer patId, @NotNull final UserRole role) {
        this.logger.info("Getting patient with id {}", patId);

        final PatientDto patient = this.patMapper.toPatientDto(
                this.getPatientByRole(patId, role)
        );

        this.logger.debug("Found patient {}", patient);
        return patient;
    }

    /**
     * Gets a patient entity by id.
     *
     * @param patId - The id of the patient to get.
     * @param role  - The role of the user requesting the patient.
     * @return The patient with the given id.
     */
    public Patient getPatientEntityById(@NotNull final Integer patId, @NotNull final UserRole role) {
        return this.getPatientByRole(patId, role);
    }

    /**
     * Gets a patient by id with the given role.
     * @param patId - The id of the patient to get.
     * @param role  - The role of the user requesting the patient.
     * @return Patient with the given id.
     */
    private Patient getPatientByRole(@NotNull final Integer patId, @NotNull final UserRole role) {
        if (role.isPatient() || role.isDoctor() || role.isAdmin()) {
            return this.patRepo.findById(patId).orElseThrow(() -> NotFoundException.forPatient(patId));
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
    private void checkEmailConflictNewPatient(@NotNull final String email) {
        this.getPatientByEmail(email).ifPresent(p -> {
            throw ConflictException.forPatientEmail(email);
        });
    }

    /**
     * Creates a new patient.
     *
     * @param newPatientDto - The patient to create.
     * @return The created patient.
     * @throws ConflictException - If the email is already in use.
     */
    public PatientDto createPatient(@NotNull final NewPatientDto newPatientDto) {
        this.logger.info("Saving patient {}", newPatientDto);

        // Convert the DTO to an entity
        final Patient newPatient = this.patMapper.toPatient(newPatientDto);

        // Check if the email is already in use in case throw an error
        this.checkEmailConflictNewPatient(newPatient.getEmail());

        return this.patMapper.toPatientDto(
                this.patRepo.save(newPatient)
        );
    }

    /**
     * Checks if the email is already in use (for an existing patient).
     *
     * @param patId - The id of the patient to check.
     * @param email - The email of the patient to check.
     * @throws ConflictException - If the email is already in use.
     */
    private void checkEmailConflictExistingPatient(@NotNull final Integer patId, @NotNull final String email) {
        // Check if the email is already in use in case throw an error
        this.getPatientByEmail(email).ifPresent(p -> {
            if (!p.getId().equals(patId)) {
                throw ConflictException.forPatientEmail(email);
            }
        });
    }

    /**
     * Updates a patient.
     *
     * @param patId - The id of the patient to update.
     * @param updatedPatientDto - The patientDto with the new data.
     * @param role - The role of the user requesting the update.
     */
    // update a patient using a patch method
    public void updatePatient(@NotNull final Integer patId, @NotNull final PatchPatientDto updatedPatientDto, @NotNull final UserRole role) {
        this.logger.info("Updating patient with id {}", patId);

        // fetch the patient entity by id, returning 404 if not found
        final Patient oldPatient = this.getPatientEntityById(patId, role);

        // convert Dto to entity
        final Patient updatedPatient = this.patMapper.patchDtoToPatient(updatedPatientDto);

        // Check if the email is already in use in case throw an error
        this.checkEmailConflictExistingPatient(oldPatient.getId(), updatedPatient.getEmail());

        // compare the new patient with the old patient and update the fields that are different
        UpdateUtils.updateIfChanged(oldPatient::getName, oldPatient::setName, updatedPatient.getName());
        UpdateUtils.updateIfChanged(oldPatient::getSurname, oldPatient::setSurname, updatedPatient.getSurname());
        UpdateUtils.updateIfChanged(oldPatient::getGender, oldPatient::setGender, updatedPatient.getGender());
        UpdateUtils.updateIfChanged(oldPatient::getBirthDate, oldPatient::setBirthDate, updatedPatient.getBirthDate());
        UpdateUtils.updateIfChanged(oldPatient::getEmail, oldPatient::setEmail, updatedPatient.getEmail());

        this.patRepo.save(oldPatient);
    }

    /**
     * Deletes a patient.
     *
     * @param patient - The patientDto to delete.
     */
    public void deletePatient(@NotNull final Patient patient) {
        this.logger.info("Deleting patient {}", patient);

        // Delete the associated user if it exists
        this.userService.deletePatient(patient);

        this.patRepo.delete(patient);
    }
}
