package be.kdg.prog5.hcs.service;

import be.kdg.prog5.hcs.domain.Appointment;
import be.kdg.prog5.hcs.domain.Doctor;
import be.kdg.prog5.hcs.domain.Patient;
import be.kdg.prog5.hcs.domain.exception.NotFoundException;
import be.kdg.prog5.hcs.repository.AppointmentRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AppointmentService {
    private final Logger LOGGER = LoggerFactory.getLogger(AppointmentService.class);
    private final AppointmentRepository appointmentRepository;

    public AppointmentService(AppointmentRepository appointmentRepository) {
        this.appointmentRepository = appointmentRepository;
    }

    public List<Appointment> getAllAppointmentForPatient(Patient patient) {
        LOGGER.info("Getting all appointments for patient: {}", patient.getId());
        final List<Appointment> allByPatient = appointmentRepository.findAllByPatient(patient);
        LOGGER.info("Found {} appointments", allByPatient.size());
        LOGGER.debug("Appointments: {}", allByPatient);
        return allByPatient;
    }

    public List<Patient> getAllPatientsForDoctor(Doctor doctor) {
        LOGGER.info("Getting all patients for doctor: {}", doctor.getId());
        final List<Patient> allByDoctor = appointmentRepository.findAllByDoctor(doctor);
        LOGGER.info("Found {} patients", allByDoctor.size());
        LOGGER.debug("Patients: {}", allByDoctor);
        return allByDoctor;
    }

    @Transactional
    public Appointment getAppointmentById(int id) {
        LOGGER.info("Getting appointment with id: {}", id);
        final Appointment appointment = appointmentRepository.findById(id).orElseThrow(() -> NotFoundException.forAppointment(id));
        // Force the loading of the prescriptions collection while the session is still open
        appointment.getPrescriptions().size();  // Triggers loading of prescriptions
        LOGGER.debug("Appointment: {}", appointment);
        return appointment;
    }

    @Transactional
    public List<Appointment> searchAppointments(String searchTerm) {
        LOGGER.info("searching all appointments");

        if (searchTerm.isEmpty()) {
            LOGGER.info("Search term is empty, returning all appointments");
            searchTerm = "%";
        }


        LOGGER.info("Searching appointments with term: {}", searchTerm);

        final List<Appointment> appointments = appointmentRepository.searchAllAppointments(searchTerm);
        LOGGER.info("Found n.{} appointments", appointments.size());
        LOGGER.debug("Appointments {}", appointments);
        return appointments;
    }


    public void deleteAppointment(Integer id) {
        LOGGER.info("Deleting appointment with id: {}", id);

        // Check if the appointment exists
        if(!appointmentRepository.existsById(id))
            throw NotFoundException.forAppointment(id);

        appointmentRepository.deleteById(id);
        LOGGER.info("Deleted appointment with id: {}", id);
    }
}
