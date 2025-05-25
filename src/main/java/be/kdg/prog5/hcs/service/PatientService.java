package be.kdg.prog5.hcs.service;

import be.kdg.prog5.hcs.security.CustomUser;
import be.kdg.prog5.hcs.domain.Patient;
import be.kdg.prog5.hcs.domain.exception.ConflictException;
import be.kdg.prog5.hcs.domain.exception.NotFoundException;
import be.kdg.prog5.hcs.repository.PatientRepository;
import be.kdg.prog5.hcs.security.SecurityUtils;
import be.kdg.prog5.hcs.security.UserDetailsServiceImpl;
import be.kdg.prog5.hcs.security.UserService;
import org.mapstruct.Named;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

@Service
public class PatientService {
    private final Logger LOGGER = LoggerFactory.getLogger(PatientService.class);
    private final PatientRepository patientRepository;;
    private final UserService userService;

    public PatientService(final PatientRepository patientRepository, UserService userService) {
        this.patientRepository = patientRepository;
        this.userService = userService;
    }

    private Optional<Patient> getPatientByEmail(final String email) {
        return patientRepository.findByEmail(email);
    }

    public List<Patient> getAllPatients() throws IllegalArgumentException {
        LOGGER.info("Getting all patients");

        // fetch user details from the security context
        final CustomUser userDetails = SecurityUtils.getCurrentUser().orElseThrow(
                () -> new AccessDeniedException("You are not logged in, you can't access this resource. Please login first.")
        );
        final List<Patient> allPatients;

        if(userDetails.isAdmin() || userDetails.isDoctor()){
            // if you are a doctor or admin, return all patients
            allPatients = patientRepository.findAll();
        } else if (userDetails.isPatient()) {
            // if you are a patient, only return yourself as a result for privacy of others
            allPatients = List.of(patientRepository.findById(userDetails.getPatient_id())
                    .orElseThrow(() -> NotFoundException.forPatient(userDetails.getPatient_id())));
        }
        else {
            throw new IllegalArgumentException("Other roles still not implemented in getAllPatients");
        }

        LOGGER.info("Found {} patients", allPatients.size());   
        LOGGER.debug("Found {} patients", allPatients);
        return allPatients;
    }

    @Named("patientIdToPatient")
    public Patient getPatientById(final Integer id) throws NotFoundException {
        LOGGER.info("Getting patient with id {}", id);
        final Patient patient = patientRepository.findById(id).orElseThrow(() -> NotFoundException.forPatient(id));
        LOGGER.debug("Found patient {}", patient);
        return patient;
    }

    public Patient createPatient(final Patient patient) throws ConflictException {
        LOGGER.info("Saving patient {}", patient);

        // Check if the email is already in use in case throw an error
        this.getPatientByEmail(patient.getEmail()).ifPresent(p -> {
            throw ConflictException.forPatientEmail(patient.getEmail());
        });

        return patientRepository.save(patient);
    }


    private <T> void updateIfChanged(final Supplier<T> getter, final Consumer<T> setter, final T newValue) {
        if (newValue != null && !newValue.equals(getter.get())) {
            setter.accept(newValue);
        }
    }

    // update a patient using a patch method
    public void updatePatient(final int id, final Patient data) throws ConflictException {
        LOGGER.info("Updating patient with id {}", id);
        final Patient patient = this.getPatientById(id);

        // Check if the email is already in use in case throw an error
        this.getPatientByEmail(data.getEmail()).ifPresent(p -> {
            if (p.getId() != id) {
                throw ConflictException.forPatientEmail(data.getEmail());
            }
        });

        // compare the new patient with the old patient and update the fields that are different
        updateIfChanged(patient::getName, patient::setName, data.getName());
        updateIfChanged(patient::getSurname, patient::setSurname, data.getSurname());
        updateIfChanged(patient::getGender, patient::setGender, data.getGender());
        updateIfChanged(patient::getBirthDate, patient::setBirthDate, data.getBirthDate());
        updateIfChanged(patient::getEmail, patient::setEmail, data.getEmail());

        patientRepository.save(patient);
    }

    public void deletePatient(final Patient patient) {
        LOGGER.info("Deleting patient {}", patient);

        // Delete the associated user if it exists
        userService.deletePatient(patient);

        patientRepository.delete(patient);
    }
}
