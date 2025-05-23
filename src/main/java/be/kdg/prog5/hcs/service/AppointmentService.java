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
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

@Service
public class AppointmentService {
    private final Logger LOGGER = LoggerFactory.getLogger(AppointmentService.class);
    private final AppointmentRepository appointmentRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final UserDetailsServiceImpl userDetailsService;

    public AppointmentService(final AppointmentRepository appointmentRepository, final PrescriptionRepository prescriptionRepository, final UserDetailsServiceImpl userDetailsService) {
        this.appointmentRepository = appointmentRepository;
        this.prescriptionRepository = prescriptionRepository;
        this.userDetailsService = userDetailsService;
    }

    private Optional<Appointment> exist(final Appointment appointment) {
        return appointmentRepository.findByDoctorAndPatientAndDateAppointmentAndLocation(
                appointment.getDoctor(),
                appointment.getPatient(),
                appointment.getDateAppointment(),
                appointment.getLocation()
        );
    }

    public List<Appointment> getAllAppointmentForPatient(final Patient patient) {
        LOGGER.info("Getting all appointments for patient: {}", patient.getId());
        final List<Appointment> allByPatient = appointmentRepository.findAllByPatient(patient);
        LOGGER.info("Found {} appointments", allByPatient.size());
        LOGGER.debug("Appointments: {}", allByPatient);
        return allByPatient;
    }

    public List<Patient> getAllPatientsForDoctor(final Doctor doctor) {
        LOGGER.info("Getting all patients for doctor: {}", doctor.getId());
        final List<Patient> allByDoctor = appointmentRepository.findAllByDoctor(doctor);
        LOGGER.info("Found {} patients", allByDoctor.size());
        LOGGER.debug("Patients: {}", allByDoctor);
        return allByDoctor;
    }

    @Transactional
    @Named("appointmentIdToAppointment")
    public Appointment getAppointmentById(final Integer appointmentId) throws NotFoundException, AccessDeniedException, IllegalArgumentException {
        LOGGER.info("Getting appointment with id: {}", appointmentId);

        // fetch user details from the security context
        final CustomUser userDetails = userDetailsService.getLoggedInUser();
        final Appointment appointment;

        // check if the user is an admin or a doctor in that case he can see all appointments
        if(userDetails.isAdmin() || userDetails.isDoctor()){
            appointment = appointmentRepository
                    .findById(appointmentId)
                    .orElseThrow(() -> NotFoundException.forAppointment(appointmentId));
        }
        else if(userDetails.isPatient()){
            appointment = appointmentRepository
                    .findByIdAndPatientId(appointmentId, userDetails.getPatient_id())
                    .orElseThrow(() -> new AccessDeniedException("You are not allowed to access this appointment"));
        }
        else{
            throw new IllegalArgumentException("Other roles still not implemented in getAppointmentById");
        }


        // Force the loading of the prescriptions collection while the session is still open
        appointment.getPrescriptions().size();  // Triggers loading of prescriptions
        LOGGER.debug("Appointment: {}", appointment);
        return appointment;
    }

    @Transactional
    public List<Appointment> searchAppointments(final String searchTerm) {
        LOGGER.info("searching all appointments");

        // fetch user details from the security context
        final CustomUser userDetails = userDetailsService.getLoggedInUser();
        final List<Appointment> appointments;

        // If the search term is empty, we return all appointments
        final String searchParameter = searchTerm.isEmpty() ? "%" : searchTerm;

        LOGGER.info("Searching appointments with term: {}, patient_id(): {}, doctor_id(): {}",
                searchParameter, userDetails.getPatient_id(), userDetails.getDoctor_id());

        // Perform the search with the user details so that the user can only see their own appointments
        // for the doctors and patients works the same
        // admins can see all appointments
        appointments = appointmentRepository.searchAllAppointments(searchParameter, userDetails.getPatient_id(), userDetails.getDoctor_id());


        LOGGER.info("Searching appointments with term: {}", searchParameter);
        LOGGER.info("Found n.{} appointments", appointments.size());
        LOGGER.debug("Appointments {}", appointments);
        return appointments;
    }


    public void deleteAppointment(final Integer id) {
        LOGGER.info("Deleting appointment with id: {}", id);

        // Check if the appointment exists
        if (!appointmentRepository.existsById(id))
            throw NotFoundException.forAppointment(id);

        appointmentRepository.deleteById(id);
        LOGGER.info("Deleted appointment with id: {}", id);
    }

    public Appointment createAppointment(final Appointment appointment) throws ConflictException {
        LOGGER.info("Creating appointment: {}", appointment);

        // check if another appointment with the same data exists already
        this.exist(appointment).ifPresent(a -> {
            throw ConflictException.forAppointment();
        });

        Appointment savedAppointment = appointmentRepository.save(appointment);

        // link all prescriptions to the appointment
        for (Prescription p : appointment.getPrescriptions()) {
            p.setAppointment(appointment);
            prescriptionRepository.save(p);
        }

        return savedAppointment;
    }

    private <T> void updateIfChanged(final Supplier<T> getter, final Consumer<T> setter, final T newValue) {
        if (newValue != null && !newValue.equals(getter.get())) {
            setter.accept(newValue);
        }
    }

    @Transactional
    public void updateAppointment(final Integer id, final Appointment data) throws ConflictException {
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
