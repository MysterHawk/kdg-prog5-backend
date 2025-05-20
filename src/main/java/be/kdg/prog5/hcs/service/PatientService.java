package be.kdg.prog5.hcs.service;

import be.kdg.prog5.hcs.domain.CustomUser;
import be.kdg.prog5.hcs.domain.Patient;
import be.kdg.prog5.hcs.domain.enums.Gender;
import be.kdg.prog5.hcs.domain.exception.NotFoundException;
import be.kdg.prog5.hcs.dto.PatientDto;
import be.kdg.prog5.hcs.dto.PatientPatchDto;
import be.kdg.prog5.hcs.dto.mapper.PatientMapper;
import be.kdg.prog5.hcs.repository.PatientRepository;
import org.mapstruct.Named;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Service
public class PatientService {
    private final Logger LOGGER = LoggerFactory.getLogger(PatientService.class);
    private final PatientRepository patientRepository;
    private final PatientMapper patientMapper;

    public PatientService(PatientRepository patientRepository, PatientMapper patientMapper) {
        this.patientRepository = patientRepository;
        this.patientMapper = patientMapper;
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
    public Patient getPatientById(Integer id) {
        LOGGER.info("Getting patient with id {}", id);
        final Patient patient = patientRepository.findById(id).orElseThrow(() -> NotFoundException.forPatient(id));
        LOGGER.debug("Found patient {}", patient);
        return patient;
    }

    public void savePatient(PatientDto patientDto) {
        LOGGER.info("Saving patient {}", patientDto);
        final Patient patient = patientMapper.toPatient(patientDto); // used mapper to convert dto to entity
        patientRepository.save(patient);
    }

    // update patient using a patch method
    public void updatePatient(Integer id, PatientPatchDto dto) {
        LOGGER.info("Updating patient with id {}", id);
        final Patient patient = patientRepository.findById(id).orElseThrow(() -> NotFoundException.forPatient(id));

        // compare the new patient with the old patient and update the fields that are different
        if (dto.getName() != null && !dto.getName().equals(patient.getName()))
            patient.setName(dto.getName());
        if (dto.getSurname() != null && !dto.getSurname().equals(patient.getSurname()))
            patient.setSurname(dto.getSurname());
        if (dto.getGender() != null){
            // convert string to enum and then compare it with the old gender
            final Gender gender = Gender.valueOf(dto.getGender().toUpperCase());
            if (!gender.equals(patient.getGender()))
                patient.setGender(gender);
        }

        if (dto.getBirthDate() != null)
        {
            // convert string to local date and then compare it with the old birth date
            final LocalDate birthDate = LocalDate.parse(dto.getBirthDate());
            if (!birthDate.equals(patient.getBirthDate()))
                patient.setBirthDate(birthDate);
        }
        if (dto.getEmail() != null && !dto.getEmail().equals(patient.getEmail()))
            patient.setEmail(dto.getEmail());

        patientRepository.save(patient);
    }
}
