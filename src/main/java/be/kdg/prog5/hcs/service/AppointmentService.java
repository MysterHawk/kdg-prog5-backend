package be.kdg.prog5.hcs.service;

import java.util.List;
import java.util.Optional;
import be.kdg.prog5.hcs.domain.Appointment;
import be.kdg.prog5.hcs.domain.Doctor;
import be.kdg.prog5.hcs.domain.Patient;
import be.kdg.prog5.hcs.domain.enums.UserRole;
import be.kdg.prog5.hcs.domain.exception.ConflictException;
import be.kdg.prog5.hcs.domain.exception.NotFoundException;
import be.kdg.prog5.hcs.repository.AppointmentRepository;
import be.kdg.prog5.hcs.utils.UpdateUtils;
import be.kdg.prog5.hcs.webapi.dto.AdminNewAppointmentDto;
import be.kdg.prog5.hcs.webapi.dto.AppointmentDto;
import be.kdg.prog5.hcs.webapi.dto.DoctorNewAppointmentDto;
import be.kdg.prog5.hcs.webapi.dto.PatchAppointmentDto;
import be.kdg.prog5.hcs.webapi.dto.PatientNewAppointmentDto;
import be.kdg.prog5.hcs.webapi.dto.mapper.AppointmentMapper;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

/**
 * Service class that handles the business logic for appointments.
 */
@Service
@Validated
@AllArgsConstructor
@SuppressWarnings({"PMD.CommentSize", "PMD.TooManyMethods"})
public class AppointmentService {
    /**
     * Logger for the AppointmentService.
     */
    private final Logger logger = LoggerFactory.getLogger(AppointmentService.class);
    /**
     * Repository for appointments.
     */
    private final AppointmentRepository appRepo;

    /**
     * AppointmentMapper for converting between Appointment and DTOs.
     */
    private final AppointmentMapper appMapper;

    /**
     * Service for handling patient-related operations.
     */
    private final PatientService patService;

    /**
     * Service for handling doctor-related operations.
     */
    private final DoctorService docService;

    /**
     * Function to check if an appointment already exists in the database.
     *
     * @param appointment the appointment to check
     * @return the appointment if it exists
     */
    private Optional<Appointment> exist(@NotNull final Appointment appointment) {
        this.logger.info("Checking if appointment exists: {}", appointment);
        return this.appRepo.findByDoctorAndPatientAndDateAppointmentAndLocation(
                appointment.getDoctor(),
                appointment.getPatient(),
                appointment.getDateAppointment(),
                appointment.getLocation()
        );
    }

    /**
     * Function to get all appointments for a given patient.
     *
     * @param patient the patient
     * @return a list of appointments for the given patient
     */
    public List<Appointment> getAllAppointmentForPatient(@NotNull final Patient patient) {
        this.logger.info("Getting all appointments for patient: {}", patient.getId());
        final List<Appointment> allByPatient = this.appRepo.findAllByPatient(patient);
        this.logger.info("Found {} appointments", allByPatient.size());
        this.logger.debug("Appointments: {}", allByPatient);
        return allByPatient;
    }

    /**
     * Function to get all patients for a given doctor.
     *
     * @param doctor the doctor
     * @return a list of patients for the given doctor
     */
    public List<Patient> getAllPatientsForDoctor(@NotNull final Doctor doctor) {
        this.logger.info("Getting all patients for doctor: {}", doctor.getId());
        final List<Patient> allByDoctor = this.appRepo.findAllByDoctor(doctor);
        this.logger.info("Found {} patients", allByDoctor.size());
        this.logger.debug("Patients: {}", allByDoctor);
        return allByDoctor;
    }

    /**
     * Function to get an appointmentDto by id.
     *
     * @param appointmentId - the appointment id
     * @param role          - the user role
     * @param doctorId      - the doctor id
     * @param patientId     - the patient id
     * @return the appointment with the given id
     */
    @Transactional
    public AppointmentDto getAppointmentById(@NotNull final Integer appointmentId,
                                             @NotNull final UserRole role,
                                             final Integer doctorId,
                                             final Integer patientId
    ) {
        this.logger.info("Getting appointment with id: {}", appointmentId);

        final Appointment appointment = this.findAppointmentByUserRole(appointmentId, role, doctorId, patientId);

        // Force the loading of the prescriptions collection while the session is still open
        if (appointment.getPrescriptions() != null) { // Avoid NPE
            this.logger.info("Appointment prescriptions size {}", appointment.getPrescriptions().size());
        }

        this.logger.debug("Appointment: {}", appointment);
        return this.appMapper.toAppointmentDto(appointment);
    }

    /**
     * Function to get an appointment entity by id.
     *
     * @param appointmentId - the appointment id
     * @param role          - the user role
     * @param doctorId      - the doctor id
     * @param patientId     - the patient id
     * @return the appointment with the given id
     */
    @Transactional
    public Appointment getAppointmentEntityById(@NotNull final Integer appointmentId,
                                                @NotNull final UserRole role,
                                                final Integer doctorId,
                                                final Integer patientId
    ) {
        final Appointment appointment = this.findAppointmentByUserRole(appointmentId, role, doctorId, patientId);

        // Force the loading of the prescriptions collection while the session is still open
        if (appointment.getPrescriptions() != null) { // Avoid NPE
            this.logger.info("prescriptions size {}", appointment.getPrescriptions().size());
        }

        return appointment;
    }

    /**
     * Function to find an appointment by user role.
     *
     * @param appId     - the appointment id
     * @param role      - the user role
     * @param doctorId  - the doctor id
     * @param patientId - the patient id
     * @return the appointment with the given id
     * @throws IllegalArgumentException - if the user role is not valid
     * @throws NotFoundException        - if the appointment is not found
     */
    private Appointment findAppointmentByUserRole(@NotNull final Integer appId,
                                                  @NotNull final UserRole role,
                                                  final Integer doctorId,
                                                  final Integer patientId
    ) {
        this.logger.info("Finding appointment by user role: {}", role);
        this.logger.debug("Appointment id: {}, Doctor id: {}, Patient id: {}", appId, doctorId, patientId);
        final Appointment result;

        if (role.isAdmin()) {
            this.logger.info("User is an admin, he can see all appointments");
            // If the user is an admin, we return the appointment by id
            result = this.appRepo.findById(appId).orElseThrow(() -> NotFoundException.forAppointment(appId));
        } else if (role.isDoctor()) {
            if (doctorId == null) {
                throw new IllegalArgumentException("Doctor id cannot be null");
            }
            // If the user is a doctor, we only return the appointment if it belongs to the doctor
            result = this.appRepo.findByIdAndDoctorId(appId, doctorId).orElseThrow(() -> NotFoundException.forAppointment(appId));
        } else if (role.isPatient()) {
            if (patientId == null) {
                throw new IllegalArgumentException("Patient id cannot be null");
            }
            // If the user is a patient, we only return the appointment if it belongs to the patient
            result = this.appRepo.findByIdAndPatientId(appId, patientId).orElseThrow(() -> NotFoundException.forAppointment(appId));
        } else {
            throw new IllegalArgumentException("Other roles still not implemented in getAppointmentById");
        }
        return result;
    }

    /**
     * Finds all appointmentsDto by the given search term and user role.
     *
     * @param searchTerm the search term
     * @param role       - the role of the user
     * @param doctorId   - the doctor id
     * @param patientId  - the patient id
     * @return the list of appointments
     */
    @Transactional
    public List<AppointmentDto> searchAppointments(@NotNull final String searchTerm,
                                                   @NotNull final UserRole role,
                                                   final Integer doctorId,
                                                   final Integer patientId
    ) {
        this.logger.info("searching all appointments");

        // If the search term is empty, we use a wildcard to remove the filters
        final String searchParameter = searchTerm.isEmpty() ? "%" : searchTerm;

        final List<AppointmentDto> appointments = this.searchAppointmentsByRole(
                        searchParameter,
                        role,
                        doctorId,
                        patientId
                ).stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();

        this.logger.info("Searching appointments with term: {}", searchParameter);
        this.logger.info("Found n.{} appointments", appointments.size());
        this.logger.debug("Appointments {}", appointments);
        return appointments;
    }

    /**
     * Finds all appointments by the given search term and user role (contains the logic for the search).
     *
     * @param searchParameter the search parameter
     * @param role            the role of the user
     * @param doctorId        the doctor id
     * @param patientId       the patient id
     * @return the list of appointments
     * @throws IllegalArgumentException if the doctor id or patient id is null
     */
    private List<Appointment> searchAppointmentsByRole(@NotNull final String searchParameter,
                                                       @NotNull final UserRole role,
                                                       final Integer doctorId,
                                                       final Integer patientId
    ) {
        this.logger.info("Searching appointments by role: {}", role);
        this.logger.debug("Search parameter: {}, Doctor id: {}, Patient id: {}", searchParameter, doctorId, patientId);
        final List<Appointment> result;

        if (role.isAdmin()) {
            this.logger.info("User is admin - fetching all appointments");
            // If the user is an admin, we return all appointments
            result = this.appRepo.searchAllAppointments(searchParameter);
        } else if (role.isDoctor()) {
            this.logger.info("User is doctor - doctor id: {}", doctorId);
            if (doctorId == null) {
                throw new IllegalArgumentException("Doctor id cannot be null");
            }
            // If the user is a doctor, we only return the appointments that belong to the doctor
            result = this.appRepo.searchAllAppointmentsForDoctor(searchParameter, doctorId);
        } else if (role.isPatient()) {
            this.logger.info("User is patient - patient id: {}", patientId);
            if (patientId == null) {
                throw new IllegalArgumentException("Patient id cannot be null");
            }
            // If the user is a patient, we only return the appointments that belong to the patient
            result = this.appRepo.searchAllAppointmentsForPatient(searchParameter, patientId);
        } else {
            throw new IllegalArgumentException("Other roles still not implemented in searchAppointments");
        }
        return result;
    }


    /**
     * Function to delete an appointment from the database.
     *
     * @param appointment the appointment to delete
     */
    @Transactional
    public void deleteAppointment(@NotNull final Appointment appointment) {
        this.logger.info("Deleting appointment: {}", appointment);
        this.appRepo.delete(appointment);
    }

    /**
     * Function to check if another appointment with the same data exists already (for creating).
     *
     * @param newAppointment the appointment to check
     * @throws ConflictException if another appointment with the same data exists already
     */
    private void checkNewAppointmentDuplicate(@NotNull final Appointment newAppointment) {
        this.exist(newAppointment).ifPresent(a -> {
            throw ConflictException.forAppointment();
        });
    }

    /**
     * Creates an appointment as a doctor for a specific patient.
     *
     * @param dto      the appointment DTO
     * @param doctorId the ID of the authenticated doctor
     * @return the created appointment
     */
    public AppointmentDto createAppointmentAsDoctor(final DoctorNewAppointmentDto dto,
                                                    final Integer doctorId) {
        this.logger.info("Creating appointment as doctor {} for patient {}",
                doctorId, dto.getPatientId());

        final Appointment appointment = this.appMapper.doctorDtoToAppointment(
                dto, doctorId, this.docService, this.patService, UserRole.DOCTOR);

        return this.createAppointment(appointment);
    }

    /**
     * Creates an appointment as a patient with a specific doctor.
     *
     * @param dto       the appointment DTO
     * @param patientId the ID of the authenticated patient
     * @return the created appointment
     */
    public AppointmentDto createAppointmentAsPatient(final PatientNewAppointmentDto dto,
                                                     final Integer patientId) {
        this.logger.info("Creating appointment as patient {} with doctor {}",
                patientId, dto.getDoctorId());

        final Appointment appointment = this.appMapper.patientDtoToAppointment(
                dto, patientId, this.docService, this.patService, UserRole.PATIENT);

        return this.createAppointment(appointment);
    }

    /**
     * Creates an appointment as an admin between any doctor and patient.
     *
     * @param dto the appointment DTO
     * @return the created appointment
     */
    public AppointmentDto createAppointmentAsAdmin(final AdminNewAppointmentDto dto) {
        this.logger.info("Creating appointment as admin between doctor {} and patient {}",
                dto.getDoctorId(), dto.getPatientId());

        final Appointment appointment = this.appMapper.adminDtoToAppointment(
                dto, this.docService, this.patService, UserRole.ADMIN);

        return this.createAppointment(appointment);
    }

    /**
     * Common method to create an appointment with duplicate checking.
     *
     * @param appointment the appointment to create
     * @return the created appointment
     */
    private AppointmentDto createAppointment(final Appointment appointment) {
        // check for duplicate appointments
        this.checkNewAppointmentDuplicate(appointment);

        return this.appMapper.toAppointmentDto(
                this.appRepo.save(appointment)
        );
    }

    /**
     * Function to check if another appointment with the same data exists already (for update).
     *
     * @param updatedApp    the appointment with the new data
     * @param appointmentId the id of the appointment to update
     * @throws ConflictException if another appointment with the same data exists already
     */
    private void checkUpdateAppointmentDuplicate(@NotNull final Appointment updatedApp, @NotNull final Integer appointmentId) {
        this.exist(updatedApp).ifPresent(a -> {
            if (!a.getId().equals(appointmentId)) {
                throw ConflictException.forAppointment();
            }
        });
    }

    /**
     * Function to check if the appointment is full (has all fields filled).
     *
     * @param updatedApp the appointment with the new data
     * @return true if the appointment is full, false otherwise
     */
    private boolean checkIfUpdatedAppointmentIsFull(@NotNull final Appointment updatedApp) {
        return updatedApp.getDateAppointment() != null
                && updatedApp.getDoctor() != null
                && updatedApp.getPatient() != null
                && updatedApp.getLocation() != null;
    }

    /**
     * Function to update an appointment.
     *
     * @param appId         the id of the appointment to update
     * @param updatedAppDto the PatchAppointmentDto with the new data
     * @param role          the role of the user that is updating the appointment
     * @param doctorId      the id of the doctor (if the user is a doctor)
     */
    @Transactional
    public void updateAppointment(@NotNull final Integer appId,
                                  @NotNull final PatchAppointmentDto updatedAppDto,
                                  @NotNull final UserRole role,
                                  final Integer doctorId) {
        this.logger.info("Updating appointment with id: {}", appId);

        // get the old appointment
        // (I don't need patientId here, because you are either a doctor or an admin)
        // patients cant update appointments
        // returns 404 if the appointment does not exist
        final Appointment oldApp = this.getAppointmentEntityById(appId, role, doctorId, null);
        // convert the updatedAppDto to an Appointment entity
        final Appointment updatedApp = this.appMapper.patchDtoToAppointment(updatedAppDto, this.docService, this.patService, role);

        // check if another appointment with the same data exists already
        // this problem only occurs if the appointment is full (has all fields filled)
        if (this.checkIfUpdatedAppointmentIsFull(updatedApp)) {
            this.checkUpdateAppointmentDuplicate(updatedApp, oldApp.getId());
        }

        // compare the new appointment with the old appointment and update the fields that are different
        UpdateUtils.updateIfChanged(oldApp::getDoctor, oldApp::setDoctor, updatedApp.getDoctor());
        UpdateUtils.updateIfChanged(oldApp::getPatient, oldApp::setPatient, updatedApp.getPatient());
        UpdateUtils.updateIfChanged(oldApp::getDateAppointment, oldApp::setDateAppointment, updatedApp.getDateAppointment());
        UpdateUtils.updateIfChanged(oldApp::getLocation, oldApp::setLocation, updatedApp.getLocation());

        this.appRepo.save(oldApp);
    }
}
