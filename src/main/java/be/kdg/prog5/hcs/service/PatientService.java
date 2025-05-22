package be.kdg.prog5.hcs.service;

import be.kdg.prog5.hcs.domain.CustomUser;
import be.kdg.prog5.hcs.domain.Patient;
import be.kdg.prog5.hcs.domain.exception.ConflictException;
import be.kdg.prog5.hcs.domain.exception.NotFoundException;
import be.kdg.prog5.hcs.repository.PatientRepository;
import org.mapstruct.Named;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

@Service
public class PatientService {
    private final Logger LOGGER = LoggerFactory.getLogger(PatientService.class);
    private final PatientRepository patientRepository;

    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    private Optional<Patient> getPatientByEmail(String email) {
        return patientRepository.findByEmail(email);
    }

    public List<Patient> getAllPatients() {
        LOGGER.info("Getting all patients");

        // stuff to get userDetails from the security context
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Object principal = authentication.getPrincipal();

        final List<Patient> allPatients;

        // extract user details from the principal
        if (principal instanceof CustomUser userDetails) {
            int userId = userDetails.getId();
            String username = userDetails.getUsername();
            Collection<? extends GrantedAuthority> roles = userDetails.getAuthorities();
            LOGGER.info("User ID: {}, Username: {}, Roles: {}", userId, username, roles);

            boolean isAdminOrDoctor = roles.stream()
                    .map(GrantedAuthority::getAuthority)  // extract the role string from each GrantedAuthority
                    .anyMatch(role -> role.equals("ROLE_ADMIN") || role.equals("ROLE_DOCTOR"));

            if(isAdminOrDoctor){
                // if you are a doctor or admin, return all patients
                allPatients = patientRepository.findAll();
            } else {
                // if you are a patient, only return yourself as a result for privacy of others
                allPatients = List.of(patientRepository.findById(userDetails.getPatient_id())
                        .orElseThrow(() -> NotFoundException.forPatient(userDetails.getPatient_id())));
            }
        }else{
            LOGGER.error("User is not logged in");
            allPatients = new ArrayList<>();
        }

        LOGGER.info("Found {} patients", allPatients.size());   
        LOGGER.debug("Found {} patients", allPatients);
        return allPatients;
    }

    @Named("patientIdToPatient")
    public Patient getPatientById(Integer id) throws NotFoundException {
        LOGGER.info("Getting patient with id {}", id);
        final Patient patient = patientRepository.findById(id).orElseThrow(() -> NotFoundException.forPatient(id));
        LOGGER.debug("Found patient {}", patient);
        return patient;
    }

    public Patient createPatient(Patient patient) throws ConflictException {
        LOGGER.info("Saving patient {}", patient);

        // Check if the email is already in use in case throw an error
        this.getPatientByEmail(patient.getEmail()).ifPresent(p -> {
            throw ConflictException.forPatientEmail(patient.getEmail());
        });

        return patientRepository.save(patient);
    }


    private <T> void updateIfChanged(Supplier<T> getter, Consumer<T> setter, T newValue) {
        if (newValue != null && !newValue.equals(getter.get())) {
            setter.accept(newValue);
        }
    }

    // update a patient using a patch method
    public void updatePatient(int id, Patient data) throws ConflictException {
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

    public void deletePatient(Patient patient) {
        LOGGER.info("Deleting patient {}", patient);
        patientRepository.delete(patient);
    }
}
