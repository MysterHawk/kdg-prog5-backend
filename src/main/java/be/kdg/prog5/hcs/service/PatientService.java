package be.kdg.prog5.hcs.service;

import be.kdg.prog5.hcs.domain.enums.UserRole;
import be.kdg.prog5.hcs.security.CustomUser;
import be.kdg.prog5.hcs.domain.Patient;
import be.kdg.prog5.hcs.domain.exception.ConflictException;
import be.kdg.prog5.hcs.domain.exception.NotFoundException;
import be.kdg.prog5.hcs.repository.PatientRepository;
import be.kdg.prog5.hcs.security.UserService;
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

@Service
@Validated
public class PatientService {
    private final Logger LOGGER = LoggerFactory.getLogger(PatientService.class);
    private final PatientRepository patientRepository;
    private final UserService userService;

    public PatientService(final PatientRepository patientRepository, final UserService userService) {
        this.patientRepository = patientRepository;
        this.userService = userService;
    }

    private Optional<Patient> getPatientByEmail(@NotNull final String email){
        return this.patientRepository.findByEmail(email);
    }

    public List<Patient> getAllPatients(@NotNull final UserRole role, final Integer patientId){
        this.LOGGER.info("Getting all patients");

        final List<Patient> allPatients = this.getPatientsByRole(role, patientId);

        this.LOGGER.info("Found {} patients", allPatients.size());
        this.LOGGER.debug("Found {} patients", allPatients);
        return allPatients;
    }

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

    public Patient getPatientById(@NotNull final Integer id, @NotNull final UserRole role){
        this.LOGGER.info("Getting patient with id {}", id);
        final Patient patient = this.getPatientByRole(id, role);
        this.LOGGER.debug("Found patient {}", patient);
        return patient;
    }

    private Patient getPatientByRole(@NotNull final Integer id, @NotNull final UserRole role) throws NotFoundException, IllegalArgumentException {
        if (role.isPatient() || role.isDoctor() || role.isAdmin()) {
            return this.patientRepository.findById(id).orElseThrow(() -> NotFoundException.forPatient(id));
        } else {
            throw new IllegalArgumentException("Other roles still not implemented in getPatientById");
        }
    }

    private void checkEmailConflictNewPatient(@NotNull final String email) throws ConflictException {
        this.getPatientByEmail(email).ifPresent(p -> {
            throw ConflictException.forPatientEmail(email);
        });
    }

    public Patient createPatient(@NotNull final Patient newPatient) throws ConflictException {
        this.LOGGER.info("Saving patient {}", newPatient);

        // Check if the email is already in use in case throw an error
        this.checkEmailConflictNewPatient(newPatient.getEmail());

        return this.patientRepository.save(newPatient);
    }

    private <T> void updateIfChanged(@NotNull final Supplier<T> getter, @NotNull final Consumer<T> setter, @NotNull final T newValue) {
        if (newValue != null && !newValue.equals(getter.get())) {
            setter.accept(newValue);
        }
    }

    private void checkEmailConflictExistingPatient(@NotNull final Integer id, @NotNull final String email) throws ConflictException {
        // Check if the email is already in use in case throw an error
        this.getPatientByEmail(email).ifPresent(p -> {
            if (!p.getId().equals(id)) {
                throw ConflictException.forPatientEmail(email);
            }
        });
    }

    // update a patient using a patch method
    public void updatePatient(@NotNull final Patient oldPatient, @NotNull final Patient updatedPatient){
        this.LOGGER.info("Updating patient with id {}", oldPatient.getId());

        // Check if the email is already in use in case throw an error
        this.checkEmailConflictExistingPatient(oldPatient.getId(), updatedPatient.getEmail());

        // compare the new patient with the old patient and update the fields that are different
        this.updateIfChanged(oldPatient::getName, oldPatient::setName, updatedPatient.getName());
        this.updateIfChanged(oldPatient::getSurname, oldPatient::setSurname, updatedPatient.getSurname());
        this.updateIfChanged(oldPatient::getGender, oldPatient::setGender, updatedPatient.getGender());
        this.updateIfChanged(oldPatient::getBirthDate, oldPatient::setBirthDate, updatedPatient.getBirthDate());
        this.updateIfChanged(oldPatient::getEmail, oldPatient::setEmail, updatedPatient.getEmail());

        this.patientRepository.save(oldPatient);

    }

    public void deletePatient(@NotNull final Patient patient) {
        this.LOGGER.info("Deleting patient {}", patient);

        // Delete the associated user if it exists
        this.userService.deletePatient(patient);

        this.patientRepository.delete(patient);
    }
}
