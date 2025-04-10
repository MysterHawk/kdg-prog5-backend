package be.kdg.prog5.hcs.service;

import be.kdg.prog5.hcs.domain.Appointment;
import be.kdg.prog5.hcs.domain.Patient;
import be.kdg.prog5.hcs.domain.exception.NotFoundException;
import be.kdg.prog5.hcs.dto.PatientDto;
import be.kdg.prog5.hcs.repository.PatientRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class PatientService {
    private final PatientRepository patientRepository;
    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    public List<Patient> getAllPatients() {
        return patientRepository.findAll();
    }

    public Patient getPatientById(Integer id) {
        return patientRepository.findById(id).orElseThrow(() -> NotFoundException.forPatient(id));
    }

    public Patient savePatient(PatientDto patientDto) {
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
