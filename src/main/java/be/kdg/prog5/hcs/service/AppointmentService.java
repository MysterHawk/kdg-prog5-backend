package be.kdg.prog5.hcs.service;

import be.kdg.prog5.hcs.domain.*;
import be.kdg.prog5.hcs.domain.enums.UserRole;
import be.kdg.prog5.hcs.domain.exception.ConflictException;
import be.kdg.prog5.hcs.domain.exception.NotFoundException;
import be.kdg.prog5.hcs.repository.AppointmentRepository;
import be.kdg.prog5.hcs.repository.PrescriptionRepository;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

@Service
@Validated
public class AppointmentService {
    private final Logger LOGGER = LoggerFactory.getLogger(AppointmentService.class);
    private final AppointmentRepository appointmentRepository;
    private final PrescriptionRepository prescriptionRepository;

    public AppointmentService(final AppointmentRepository appointmentRepository, final PrescriptionRepository prescriptionRepository) {
        this.appointmentRepository = appointmentRepository;
        this.prescriptionRepository = prescriptionRepository;
    }

    private Optional<Appointment> exist(@NotNull final Appointment appointment) {
        return appointmentRepository.findByDoctorAndPatientAndDateAppointmentAndLocation(
                appointment.getDoctor(),
                appointment.getPatient(),
                appointment.getDateAppointment(),
                appointment.getLocation()
        );
    }

    public List<Appointment> getAllAppointmentForPatient(@NotNull final Patient patient) {
        LOGGER.info("Getting all appointments for patient: {}", patient.getId());
        final List<Appointment> allByPatient = appointmentRepository.findAllByPatient(patient);
        LOGGER.info("Found {} appointments", allByPatient.size());
        LOGGER.debug("Appointments: {}", allByPatient);
        return allByPatient;
    }

    public List<Patient> getAllPatientsForDoctor(@NotNull final Doctor doctor) {
        LOGGER.info("Getting all patients for doctor: {}", doctor.getId());
        final List<Patient> allByDoctor = appointmentRepository.findAllByDoctor(doctor);
        LOGGER.info("Found {} patients", allByDoctor.size());
        LOGGER.debug("Patients: {}", allByDoctor);
        return allByDoctor;
    }

    @Transactional
    public Appointment getAppointmentById(@NotNull final Integer appointmentId,
                                          @NotNull final UserRole role,
                                          final Integer doctorId,
                                          final Integer patientId
    ) {
        LOGGER.info("Getting appointment with id: {}", appointmentId);

        final Appointment appointment = findAppointmentByUserRole(appointmentId, role, doctorId, patientId);

        // Force the loading of the prescriptions collection while the session is still open
        LOGGER.info("Appointment prescriptions size {}", appointment.getPrescriptions().size());
        LOGGER.debug("Appointment: {}", appointment);
        return appointment;
    }

    private Appointment findAppointmentByUserRole(@NotNull final Integer appointmentId,
                                                  @NotNull final UserRole role,
                                                  final Integer doctorId,
                                                  final Integer patientId
    ) throws IllegalArgumentException, NotFoundException {

        if (role.isAdmin()) {
            LOGGER.info("User is an admin, he can see all appointments");
            return appointmentRepository
                    .findById(appointmentId)
                    .orElseThrow(() -> NotFoundException.forAppointment(appointmentId));
        } else if (role.isDoctor()) {
            if (doctorId == null)
                throw new IllegalArgumentException("Doctor id cannot be null");

            return appointmentRepository
                    .findByIdAndDoctorId(appointmentId, doctorId)
                    .orElseThrow(() -> NotFoundException.forAppointment(appointmentId));
        } else if (role.isPatient()) {
            if (patientId == null)
                throw new IllegalArgumentException("Patient id cannot be null");

            return appointmentRepository
                    .findByIdAndPatientId(appointmentId, patientId)
                    .orElseThrow(() -> NotFoundException.forAppointment(appointmentId));
        } else {
            throw new IllegalArgumentException("Other roles still not implemented in getAppointmentById");
        }
    }

    @Transactional
    public List<Appointment> searchAppointments(@NotNull final String searchTerm,
                                                @NotNull final UserRole role,
                                                final Integer doctorId,
                                                final Integer patientId
    ) {
        LOGGER.info("searching all appointments");

        // If the search term is empty, we use a wildcard to remove the filters
        final String searchParameter = searchTerm.isEmpty() ? "%" : searchTerm;

        final List<Appointment> appointments = searchAppointmentsByRole(
                searchParameter,
                role,
                doctorId,
                patientId
        );

        LOGGER.info("Searching appointments with term: {}", searchParameter);
        LOGGER.info("Found n.{} appointments", appointments.size());
        LOGGER.debug("Appointments {}", appointments);
        return appointments;
    }

    private List<Appointment> searchAppointmentsByRole(@NotNull final String searchParameter,
                                                       @NotNull final UserRole role,
                                                       final Integer doctorId,
                                                       final Integer patientId
    ) throws IllegalArgumentException {

        if (role.isAdmin()) {
            LOGGER.info("User is admin - fetching all appointments");
            return appointmentRepository.searchAllAppointments(searchParameter);
        } else if (role.isDoctor()) {
            LOGGER.info("User is doctor - doctor id: {}", doctorId);
            if (doctorId == null)
                throw new IllegalArgumentException("Doctor id cannot be null");

            return appointmentRepository.searchAllAppointmentsForDoctor(searchParameter, doctorId);
        } else if (role.isPatient()) {
            LOGGER.info("User is patient - patient id: {}", patientId);
            if (patientId == null)
                throw new IllegalArgumentException("Patient id cannot be null");

            return appointmentRepository.searchAllAppointmentsForPatient(searchParameter, patientId);
        } else {
            throw new IllegalArgumentException("Other roles still not implemented in searchAppointments");
        }
    }


    @Transactional
    public void deleteAppointment(@NotNull final Appointment appointment) {
        LOGGER.info("Deleting appointment: {}", appointment);
        appointmentRepository.delete(appointment);
    }

    private void checkNewAppointmentDuplicate(@NotNull final Appointment newAppointment) throws ConflictException {
        this.exist(newAppointment).ifPresent(a -> {
            throw ConflictException.forAppointment();
        });
    }

    public Appointment createAppointment(@NotNull final Appointment newAppointment) {
        LOGGER.info("Creating appointment: {}", newAppointment);
        // check if another appointment with the same data exists already
        checkNewAppointmentDuplicate(newAppointment);

        // save the appointment
        final Appointment savedAppointment = appointmentRepository.save(newAppointment);

        // link all prescriptions to the appointment
        for (Prescription p : newAppointment.getPrescriptions()) {
            p.setAppointment(savedAppointment);
            prescriptionRepository.save(p);
        }

        return savedAppointment;
    }

    private <T> void updateIfChanged(@NotNull final Supplier<T> getter, @NotNull final Consumer<T> setter, @NotNull final T newValue) {
        if (newValue != null && !newValue.equals(getter.get())) {
            setter.accept(newValue);
        }
    }

    private void checkUpdateAppointmentDuplicate(@NotNull final Appointment updatedAppointment) throws ConflictException {
        this.exist(updatedAppointment).ifPresent(a -> {
            if (!a.getId().equals(updatedAppointment.getId())) {
                throw ConflictException.forAppointment();
            }
        });
    }

    @Transactional
    public void updateAppointment(@NotNull final Appointment oldAppointment,
                                  @NotNull final Appointment updatedAppointment
    ) {
        LOGGER.info("Updating appointment with id: {}", oldAppointment.getId());

        // check if another appointment with the same data exists already
        checkUpdateAppointmentDuplicate(updatedAppointment);

        // Handle prescriptions separately and properly
        if (updatedAppointment.getPrescriptions() != null) {
            List<Prescription> newPrescriptions = updatedAppointment.getPrescriptions();

            // remove prescriptions no longer in the updated list
            oldAppointment.getPrescriptions().removeIf(p -> !newPrescriptions.contains(p));

            // add prescriptions that are new
            for (Prescription p : newPrescriptions) {
                if (!oldAppointment.getPrescriptions().contains(p)) {
                    p.setAppointment(oldAppointment);
                    oldAppointment.getPrescriptions().add(p);
                }
            }
        }

        // compare the new appointment with the old appointment and update the fields that are different
        updateIfChanged(oldAppointment::getDoctor, oldAppointment::setDoctor, updatedAppointment.getDoctor());
        updateIfChanged(oldAppointment::getPatient, oldAppointment::setPatient, updatedAppointment.getPatient());
        updateIfChanged(oldAppointment::getDateAppointment, oldAppointment::setDateAppointment, updatedAppointment.getDateAppointment());
        updateIfChanged(oldAppointment::getPrescriptions, oldAppointment::setPrescriptions, updatedAppointment.getPrescriptions());
        updateIfChanged(oldAppointment::getLocation, oldAppointment::setLocation, updatedAppointment.getLocation());

        appointmentRepository.save(oldAppointment);
    }
}
