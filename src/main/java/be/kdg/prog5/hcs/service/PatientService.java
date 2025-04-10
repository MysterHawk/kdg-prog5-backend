package be.kdg.prog5.hcs.service;

import be.kdg.prog5.hcs.domain.Appointment;
import be.kdg.prog5.hcs.domain.Patient;
import be.kdg.prog5.hcs.domain.exception.NotFoundException;
import be.kdg.prog5.hcs.dto.PatientDto;
import be.kdg.prog5.hcs.repository.PatientRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class PatientService {
    private final Logger LOGGER = LoggerFactory.getLogger(DoctorService.class);
    private final PatientRepository patientRepository;

    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    public List<Patient> getAllPatients() {
        LOGGER.info("Getting all patients");
        List<Patient> allPatients = patientRepository.findAll();
        LOGGER.info("Found {} patients", allPatients.size());   
        LOGGER.debug("Found {} patients", allPatients);
        return allPatients;
    }

    public Patient getPatientById(Integer id) {
        LOGGER.info("Getting patient with id {}", id);
        Patient patient = patientRepository.findById(id).orElseThrow(() -> NotFoundException.forPatient(id));
        LOGGER.debug("Found patient {}", patient);
        return patient;
    }

    public Patient savePatient(PatientDto patientDto) {
        LOGGER.info("Saving patient {}", patientDto);
        Patient patient = new Patient();
        patient.setName(patientDto.getName());
        patient.setSurname(patientDto.getSurname());
        patient.setEmail(patientDto.getEmail());
        patient.setGender(patientDto.getGender());
        patient.setBirthDate(patientDto.getBirthDate());
        patient.setAppointments(new ArrayList<>()); // initialize empty appointments
        return patientRepository.save(patient);
    }

}
