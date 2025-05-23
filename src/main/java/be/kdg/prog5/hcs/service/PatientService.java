package be.kdg.prog5.hcs.service;

import be.kdg.prog5.hcs.domain.CustomUser;
import be.kdg.prog5.hcs.domain.Patient;
import be.kdg.prog5.hcs.domain.User;
import be.kdg.prog5.hcs.domain.exception.ConflictException;
import be.kdg.prog5.hcs.domain.exception.NotFoundException;
import be.kdg.prog5.hcs.repository.PatientRepository;
import be.kdg.prog5.hcs.repository.UserRepository;
import org.mapstruct.Named;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

@Service
public class PatientService {
    private final Logger LOGGER = LoggerFactory.getLogger(PatientService.class);
    private final PatientRepository patientRepository;
    private final UserDetailsServiceImpl userDetailsService;

    public PatientService(final PatientRepository patientRepository, final UserDetailsServiceImpl userDetailsService) {
        this.patientRepository = patientRepository;
        this.userDetailsService = userDetailsService;
    }

    private Optional<Patient> getPatientByEmail(final String email) {
        return patientRepository.findByEmail(email);
    }

    public List<Patient> getAllPatients() throws IllegalArgumentException {
        LOGGER.info("Getting all patients");

        // fetch user details from the security context
        final CustomUser userDetails = userDetailsService.getLoggedInUser();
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
        userDetailsService.deletePatient(patient);

        patientRepository.delete(patient);
    }
}
