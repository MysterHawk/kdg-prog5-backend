package be.kdg.prog5.hcs.service;

import be.kdg.prog5.hcs.domain.*;
import be.kdg.prog5.hcs.domain.exception.ConflictException;
import be.kdg.prog5.hcs.domain.exception.NotFoundException;
import be.kdg.prog5.hcs.repository.AppointmentRepository;
import be.kdg.prog5.hcs.repository.PrescriptionRepository;
import jakarta.transaction.Transactional;
import org.mapstruct.Named;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

@Service
public class AppointmentService {
    private final Logger LOGGER = LoggerFactory.getLogger(AppointmentService.class);
    private final AppointmentRepository appointmentRepository;
    private final PrescriptionRepository prescriptionRepository;

    public AppointmentService(AppointmentRepository appointmentRepository, PrescriptionRepository prescriptionRepository) {
        this.appointmentRepository = appointmentRepository;
        this.prescriptionRepository = prescriptionRepository;
    }

    private Optional<Appointment> exist(Appointment appointment){
        return appointmentRepository.findByDoctorAndPatientAndDateAppointmentAndLocation(
                appointment.getDoctor(),
                appointment.getPatient(),
                appointment.getDateAppointment(),
                appointment.getLocation()
        );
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
    @Named("appointmentIdToAppointment")
    public Appointment getAppointmentById(Integer appointmentId) throws NotFoundException {
        LOGGER.info("Getting appointment with id: {}", appointmentId);
        final Appointment appointment = appointmentRepository.findById(appointmentId).orElseThrow(() -> NotFoundException.forAppointment(appointmentId));
        // Force the loading of the prescriptions collection while the session is still open
        appointment.getPrescriptions().size();  // Triggers loading of prescriptions
        LOGGER.debug("Appointment: {}", appointment);
        return appointment;
    }

    @Transactional
    public List<Appointment> searchAppointments(String searchTerm) {
        LOGGER.info("searching all appointments");

        // stuff to get userDetails from the security context
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Object principal = authentication.getPrincipal();
        final List<Appointment> appointments;

        if (searchTerm.isEmpty()) {
            LOGGER.info("Search term is empty, returning all appointments");
            searchTerm = "%";
        }

        // extract user details from the principal
        if (principal instanceof CustomUser userDetails) {
            int userId = userDetails.getId();
            String username = userDetails.getUsername();
            Collection<? extends GrantedAuthority> roles = userDetails.getAuthorities();
            LOGGER.info("User ID: {}, Username: {}, Roles: {}", userId, username, roles);

            // Perform the search with the user details so that the user can only see their own appointments
            // for the doctors and patients works the same
            // admins can see all appointments
            LOGGER.info("Searching appointments with term: {}, patient_id(): {}, doctor_id(): {}",
                    searchTerm, userDetails.getPatient_id(), userDetails.getDoctor_id());
            appointments = appointmentRepository.searchAllAppointments(searchTerm, userDetails.getPatient_id(), userDetails.getDoctor_id());
        }
        else{
            LOGGER.info("User is not authenticated, returning empty list");
            appointments = new ArrayList<>();
        }


        LOGGER.info("Searching appointments with term: {}", searchTerm);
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

    public Appointment createAppointment(Appointment appointment) throws ConflictException {
        LOGGER.info("Creating appointment: {}", appointment);

        // check if another appointment with the same data exists already
        this.exist(appointment).ifPresent(a -> {
            throw ConflictException.forAppointment();
        });

        Appointment savedAppointment =  appointmentRepository.save(appointment);

        // link all prescriptions to the appointment
        for (Prescription p : appointment.getPrescriptions()) {
            p.setAppointment(appointment);
            prescriptionRepository.save(p);
        }

        return savedAppointment;
    }

    private <T> void updateIfChanged(Supplier<T> getter, Consumer<T> setter, T newValue) {
        if (newValue != null && !newValue.equals(getter.get())) {
            setter.accept(newValue);
        }
    }

    @Transactional
    public void updateAppointment(Integer id, Appointment data) throws ConflictException {
        LOGGER.info("Updating appointment with id: {}", id);

        final Appointment appointment = this.getAppointmentById(id);

        // check if another appointment with the same data exists already
        this.exist(data).ifPresent(a -> {
            if (!a.getId().equals(id)) {
                throw ConflictException.forAppointment();
            }
        });

        // Handle prescriptions separately and properly
        if (data.getPrescriptions() != null) {
            // Clear existing prescriptions first
            if (appointment.getPrescriptions() != null) {
                appointment.getPrescriptions().forEach(p -> p.setAppointment(null));
                appointment.getPrescriptions().clear();
            }

            // Add new prescriptions
            appointment.setPrescriptions(new ArrayList<>(data.getPrescriptions()));
            appointment.getPrescriptions().forEach(p -> p.setAppointment(appointment));
        }

        // compare the new appointment with the old appointment and update the fields that are different
        updateIfChanged(appointment::getDoctor, appointment::setDoctor, data.getDoctor());
        updateIfChanged(appointment::getPatient, appointment::setPatient, data.getPatient());
        updateIfChanged(appointment::getDateAppointment, appointment::setDateAppointment, data.getDateAppointment());
        updateIfChanged(appointment::getPrescriptions, appointment::setPrescriptions, data.getPrescriptions());
        updateIfChanged(appointment::getLocation, appointment::setLocation, data.getLocation());

        appointmentRepository.save(appointment);
    }
}
