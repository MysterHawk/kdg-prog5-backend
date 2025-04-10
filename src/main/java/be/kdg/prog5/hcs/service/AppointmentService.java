package be.kdg.prog5.hcs.service;

import be.kdg.prog5.hcs.domain.Appointment;
import be.kdg.prog5.hcs.domain.Doctor;
import be.kdg.prog5.hcs.domain.Patient;
import be.kdg.prog5.hcs.domain.exception.NotFoundException;
import be.kdg.prog5.hcs.repository.AppointmentRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AppointmentService {
    private final AppointmentRepository appointmentRepository;
    public AppointmentService(AppointmentRepository appointmentRepository) {
        this.appointmentRepository = appointmentRepository;
    }

    public List<Appointment> getAllAppointmentForPatient(Patient patient) {
        return appointmentRepository.findAllByPatient(patient);
    }

    public List<Patient> getAllPatientsForDoctor(Doctor doctor) {
        return appointmentRepository.findAllByDoctor(doctor);
    }

    @Transactional
    public Appointment getAppointmentById(int id) {
        Appointment appointment = appointmentRepository.findById(id).orElseThrow(() -> NotFoundException.forAppointment(id));
        // Force the loading of the prescriptions collection while the session is still open
        appointment.getPrescriptions().size();  // Triggers loading of prescriptions
        return appointment;
    }


}
