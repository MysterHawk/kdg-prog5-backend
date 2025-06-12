package be.kdg.prog5.hcs.service;

import be.kdg.prog5.hcs.domain.Appointment;
import be.kdg.prog5.hcs.domain.Doctor;
import be.kdg.prog5.hcs.domain.Patient;
import be.kdg.prog5.hcs.domain.Prescription;
import be.kdg.prog5.hcs.domain.exception.NotFoundException;
import be.kdg.prog5.hcs.repository.AppointmentRepository;
import be.kdg.prog5.hcs.repository.DoctorRepository;
import be.kdg.prog5.hcs.repository.PatientRepository;
import be.kdg.prog5.hcs.repository.PrescriptionRepository;
import be.kdg.prog5.hcs.security.CustomUser;
import jakarta.validation.constraints.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

/**
 * This service is used to check if a user is authorized to perform a certain action.
 */
@Service
@Validated
public class AuthorizationService {

    private static final Logger logger = LoggerFactory.getLogger(AuthorizationService.class);

    private final PatientRepository patientRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;

    /**
     * @param patientRepository      - the patient repository
     * @param prescriptionRepository - the prescription repository
     * @param appointmentRepository  - the appointment repository
     * @param doctorRepository       - the doctor repository
     */
    public AuthorizationService(final PatientRepository patientRepository, final PrescriptionRepository prescriptionRepository,
                                final AppointmentRepository appointmentRepository, final DoctorRepository doctorRepository) {
        this.patientRepository = patientRepository;
        this.prescriptionRepository = prescriptionRepository;
        this.appointmentRepository = appointmentRepository;
        this.doctorRepository = doctorRepository;
    }

    /**
     * Fetch doctor by id
     *
     * @param doctorId - the id of the doctor
     * @return Doctor - the doctor with the given id
     * @throws NotFoundException - if the doctor with the given id does not exist
     */
    // -- Generic entity retrieval with exception handling
    private Doctor getDoctorById(final int doctorId) {
        return this.doctorRepository.findById(doctorId)
                .orElseThrow(() -> NotFoundException.forDoctor(doctorId));
    }

    /**
     * Fetch patient by id
     *
     * @param patientId - the id of the patient
     * @return Patient - the patient with the given id
     * @throws NotFoundException - if the patient with the given id does not exist
     */
    private Patient getPatientById(final int patientId) {
        return this.patientRepository.findById(patientId)
                .orElseThrow(() -> NotFoundException.forPatient(patientId));
    }

    /**
     * Fetch appointment by id
     *
     * @param appointmentId - the id of the appointment
     * @return Appointment - the appointment with the given id
     * @throws NotFoundException - if the appointment with the given id does not exist
     */
    private Appointment getAppointmentById(final int appointmentId) {
        return this.appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> NotFoundException.forAppointment(appointmentId));
    }

    /**
     * Fetch prescription by id
     *
     * @param prescriptionId - the id of the prescription
     * @return Prescription - the prescription with the given id
     * @throws NotFoundException - if the prescription with the given id does not exist
     */
    private Prescription getPrescriptionById(final int prescriptionId) {
        return this.prescriptionRepository.findById(prescriptionId)
                .orElseThrow(() -> NotFoundException.forPrescription(prescriptionId));
    }

    /**
     * @param user - the user to check
     * @return boolean - true if not null, false otherwise
     */
    // -- Null safety helpers
    private boolean isValidUser(final CustomUser user) {
        if (user == null) {
            logger.warn("Authorization check attempted with null user");
            return false;
        }
        return true;
    }

    /**
     * @param entity - the entity to check
     * @return boolean - true if not null, false otherwise
     */
    private boolean isValidEntity(final Object entity) {
        return entity != null;
    }

    // -- Ownership check helpers

    /**
     * @param user   - the user to check
     * @param doctor - the doctor to check
     * @return boolean - true if the user is a doctor and owner of the doctor, false otherwise
     */
    private boolean isDoctorOwner(@NotNull final CustomUser user, @NotNull final Doctor doctor) {
        return user.isDoctor() && doctor.getId().equals(user.getDoctorId());
    }

    /**
     * @param user    - the user to check
     * @param patient - the patient to check
     * @return boolean - true if the user is a patient and owner of the patient, false otherwise
     */
    private boolean isPatientOwner(@NotNull final CustomUser user, @NotNull final Patient patient) {
        return user.isPatient() && patient.getId().equals(user.getPatientId());
    }

    /**
     * @param user        - the user to check
     * @param appointment - the appointment to check
     * @return boolean - true if the user is a doctor and owner of the appointment, false otherwise
     */
    private boolean isAppointmentDoctorOwner(@NotNull final CustomUser user, @NotNull final Appointment appointment) {
        return user.isDoctor() && appointment.getDoctor().getId().equals(user.getDoctorId());
    }

    /**
     * @param user        - the user to check
     * @param appointment - the appointment to check
     * @return boolean - true if the user is a patient and owner of the appointment, false otherwise
     */
    private boolean isAppointmentPatientOwner(@NotNull final CustomUser user, @NotNull final Appointment appointment) {
        return user.isPatient() && appointment.getPatient().getId().equals(user.getPatientId());
    }

    /**
     * @param user         - the user to check
     * @param prescription - the prescription to check
     * @return boolean - true if the user is a doctor and owner of the prescription, false otherwise
     */
    private boolean isPrescriptionDoctorOwner(@NotNull final CustomUser user, @NotNull final Prescription prescription) {
        return user.isDoctor() && prescription.getAppointment().getDoctor().getId().equals(user.getDoctorId());
    }

    /**
     * @param user         - the user to check
     * @param prescription - the prescription to check
     * @return boolean - true if the user is a patient and owner of the prescription, false otherwise
     */
    private boolean isPrescriptionPatientOwner(@NotNull final CustomUser user, @NotNull final Prescription prescription) {
        return user.isPatient() && prescription.getAppointment().getPatient().getId().equals(user.getPatientId());
    }

    // -- Core authorization logic

    /**
     * @param user        - the user to check
     * @param appointment - the appointment to check
     * @return boolean - true if the user can update or delete the appointment, false otherwise
     */
    private boolean canUpdateOrDeleteAppointment(@NotNull final CustomUser user, final Appointment appointment) {
        if (!this.isValidEntity(appointment)) return false;

        if (user.isAdmin()) return true;
        if (user.isDoctor()) return this.isAppointmentDoctorOwner(user, appointment);

        return false;
    }

    /**
     * @param user         - the user to check
     * @param prescription - the prescription to check
     * @return boolean - true if the user can update or delete the prescription, false otherwise
     */
    private boolean canUpdateOrDeletePrescription(@NotNull final CustomUser user, final Prescription prescription) {
        if (!this.isValidEntity(prescription)) return false;

        if (user.isAdmin()) return true;
        if (user.isDoctor()) return this.isPrescriptionDoctorOwner(user, prescription);

        return false;
    }

    /**
     * @param user   - the user to check
     * @param doctor - the doctor to check
     * @return boolean - true if the user can update the doctor, false otherwise
     */
    private boolean canUpdateDoctor(@NotNull final CustomUser user, final Doctor doctor) {
        if (!this.isValidEntity(doctor)) return false;

        if (user.isAdmin()) return true;
        if (user.isDoctor()) return this.isDoctorOwner(user, doctor);

        return false;
    }

    /**
     * @param user    - the user to check
     * @param patient - the patient to check
     * @return boolean - true if the user can update the patient, false otherwise
     */
    private boolean canUpdatePatient(@NotNull final CustomUser user, final Patient patient) {
        if (!this.isValidEntity(patient)) return false;

        if (user.isAdmin()) return true;
        if (user.isDoctor()) return true;
        if (user.isPatient()) return this.isPatientOwner(user, patient);

        return false;
    }


    // -- Delete authorization (admin only)

    /**
     * @param user   - the user to check
     * @param doctor - the doctor to check
     * @return true if the user is an admin and the doctor is valid
     */
    public boolean canDeleteDoctor(@NotNull final CustomUser user, final Doctor doctor) {
        return this.isValidEntity(doctor) && user.isAdmin();
    }

    /**
     * @param user    - the user to check
     * @param patient - the patient to check
     * @return true if the user is an admin and the patient is valid
     */
    public boolean canDeletePatient(@NotNull final CustomUser user, final Patient patient) {
        return this.isValidEntity(patient) && user.isAdmin();
    }

    // -- Create authorization

    /**
     * @param user - the user to check
     * @return true if the user is a doctor
     */
    public boolean canUpdateProfileDoctor(final CustomUser user) {
        if (!this.isValidUser(user)) return false;

        final boolean canUpdateProfile = user.isDoctor();
        logger.debug("User {} canUpdateProfileDoctor: {}", user.getUsername(), canUpdateProfile);
        return canUpdateProfile;
    }

    /**
     * @param user - the user to check
     * @return true if the user is a patient
     */
    public boolean canUpdateProfilePatient(final CustomUser user) {
        if (!this.isValidUser(user)) return false;

        final boolean canUpdateProfile = user.isPatient();
        logger.debug("User {} canUpdateProfilePatient: {}", user.getUsername(), canUpdateProfile);
        return canUpdateProfile;
    }

    /**
     * @param user     - the user to check
     * @param doctorId - the doctor to check
     * @return true if the user is an admin
     */
    public boolean canAccessEditPageDoctor(final CustomUser user, @NotNull final Integer doctorId) {
        if (!this.isValidUser(user)) return false;

        // check if the doctor exists, else return 404
        this.getDoctorById(doctorId);

        final boolean canAccessEditPage = user.isAdmin();
        logger.debug("User {} canAccessEditPageDoctor: {}", user.getUsername(), canAccessEditPage);
        return canAccessEditPage;
    }

    /**
     * @param user      - the user to check
     * @param patientId - the patient to check
     * @return true if the user is an admin or a doctor
     */
    public boolean canAccessEditPagePatient(final CustomUser user, @NotNull final Integer patientId) {
        if (!this.isValidUser(user)) return false;

        // check if the patient exists, else return 404
        this.getPatientById(patientId);

        final boolean canAccessEditPage = user.isAdmin() || user.isDoctor();
        logger.debug("User {} canAccessEditPagePatient: {}", user.getUsername(), canAccessEditPage);
        return canAccessEditPage;
    }

    /**
     * @param user - the user to check
     * @return true if the user is an admin
     */
    public boolean canCreateDoctor(final CustomUser user) {
        if (!this.isValidUser(user)) return false;

        final boolean canCreate = user.isAdmin();
        logger.debug("User {} canCreateDoctor: {}", user.getUsername(), canCreate);
        return canCreate;
    }

    /**
     * @param user - the user to check
     * @return true if the user is an admin or a doctor
     */
    public boolean canCreatePatient(final CustomUser user) {
        if (!this.isValidUser(user)) return false;

        final boolean canCreate = user.isAdmin() || user.isDoctor();
        logger.debug("User {} canCreatePatient: {}", user.getUsername(), canCreate);
        return canCreate;
    }

    /**
     * @param user - the user to check
     * @return true if the user is an admin or a doctor or a patient
     */
    public boolean canCreateAppointment(final CustomUser user) {
        if (!this.isValidUser(user)) return false;

        final boolean canCreate = user.isAdmin() || user.isDoctor() || user.isPatient();
        logger.debug("User {} canCreateAppointment: {}", user.getUsername(), canCreate);
        return canCreate;
    }

    /**
     * @param user - the user to check
     * @return true if the user is an admin or a doctor
     */
    public boolean canCreatePrescription(final CustomUser user) {
        if (!this.isValidUser(user)) return false;

        final boolean canCreate = user.isAdmin() || user.isDoctor();
        logger.debug("User {} canCreatePrescription: {}", user.getUsername(), canCreate);
        return canCreate;
    }

    // -- Read authorization

    /**
     * @param user     - the user to check
     * @param doctorId - the doctor id to check
     * @return true if the user is an admin or a patient or the doctor owner
     */
    public boolean canReadDoctor(final CustomUser user, @NotNull final Integer doctorId) {
        if (!this.isValidUser(user)) return false;

        final Doctor doctor = this.getDoctorById(doctorId);

        if (user.isAdmin() || user.isPatient()) {
            logger.debug("User {} canReadDoctor {}: true (admin/patient)", user.getUsername(), doctorId);
            return true;
        }
        if (user.isDoctor()) {
            final boolean canRead = this.isDoctorOwner(user, doctor);
            logger.debug("User {} canReadDoctor {}: {} (ownership check)", user.getUsername(), doctorId, canRead);
            return canRead;
        }

        logger.debug("User {} canReadDoctor {}: false", user.getUsername(), doctorId);
        return false;
    }

    /**
     * @param user      - the user to check
     * @param patientId - the patient id to check
     * @return true if the user is an admin or a doctor or the patient owner
     */
    public boolean canReadPatient(final CustomUser user, @NotNull final Integer patientId) {
        if (!this.isValidUser(user)) return false;

        final Patient patient = this.getPatientById(patientId);

        if (user.isAdmin() || user.isDoctor()) {
            logger.debug("User {} canReadPatient {}: true (admin/doctor)", user.getUsername(), patientId);
            return true;
        }
        if (user.isPatient()) {
            final boolean canRead = this.isPatientOwner(user, patient);
            logger.debug("User {} canReadPatient {}: {} (ownership check)", user.getUsername(), patientId, canRead);
            return canRead;
        }

        logger.debug("User {} canReadPatient {}: false", user.getUsername(), patientId);
        return false;
    }

    /**
     * @param user          - the user to check
     * @param appointmentId - the appointment id to check
     * @return true if the user is an admin or a doctor owner or the patient owner
     */
    public boolean canReadAppointment(final CustomUser user, @NotNull final Integer appointmentId) {
        if (!this.isValidUser(user)) return false;

        final Appointment appointment = this.getAppointmentById(appointmentId);

        if (user.isAdmin()) {
            logger.debug("User {} canReadAppointment {}: true (admin)", user.getUsername(), appointmentId);
            return true;
        }
        if (user.isDoctor()) {
            final boolean canRead = this.isAppointmentDoctorOwner(user, appointment);
            logger.debug("User {} canReadAppointment {}: {} (doctor ownership)", user.getUsername(), appointmentId, canRead);
            return canRead;
        }
        if (user.isPatient()) {
            final boolean canRead = this.isAppointmentPatientOwner(user, appointment);
            logger.debug("User {} canReadAppointment {}: {} (patient ownership)", user.getUsername(), appointmentId, canRead);
            return canRead;
        }

        logger.debug("User {} canReadAppointment {}: false", user.getUsername(), appointmentId);
        return false;
    }

    /**
     * @param user           - the user to check
     * @param prescriptionId - the prescription to check
     * @return true if the user is an admin or a doctor owner or the patient owner
     */
    public boolean canReadPrescription(final CustomUser user, @NotNull final Integer prescriptionId) {
        if (!this.isValidUser(user)) return false;

        final Prescription prescription = this.getPrescriptionById(prescriptionId);

        if (user.isAdmin()) {
            logger.debug("User {} canReadPrescription {}: true (admin)", user.getUsername(), prescriptionId);
            return true;
        }
        if (user.isDoctor()) {
            final boolean canRead = this.isPrescriptionDoctorOwner(user, prescription);
            logger.debug("User {} canReadPrescription {}: {} (doctor ownership)", user.getUsername(), prescriptionId, canRead);
            return canRead;
        }
        if (user.isPatient()) {
            final boolean canRead = this.isPrescriptionPatientOwner(user, prescription);
            logger.debug("User {} canReadPrescription {}: {} (patient ownership)", user.getUsername(), prescriptionId, canRead);
            return canRead;
        }

        logger.debug("User {} canReadPrescription {}: false", user.getUsername(), prescriptionId);
        return false;
    }

    /**
     * @param user - the user to check
     * @return true if the user is an admin or a doctor
     */
    public boolean canReadAllPatients(final CustomUser user) {
        if (!this.isValidUser(user)) return false;

        final boolean canRead = user.isAdmin() || user.isDoctor() || user.isPatient();
        logger.debug("User {} canReadAllPatients: {}", user.getUsername(), canRead);
        return canRead;
    }

    /**
     * @param user - the user to check
     * @return true if the user is an admin or a doctor
     */
    public boolean canReadAllPatientsPage(final CustomUser user) {
        if (!this.isValidUser(user)) return false;

        final boolean canRead = user.isAdmin() || user.isDoctor();
        logger.debug("User {} canReadAllPatientsPage: {}", user.getUsername(), canRead);
        return canRead;
    }

    /**
     * @param user - the user to check
     * @return true if the user is an admin or a doctor or a patient
     */
    public boolean canReadAllDoctors(final CustomUser user) {
        if (!this.isValidUser(user)) return false;

        final boolean canRead = user.isAdmin() || user.isPatient() || user.isDoctor();
        logger.debug("User {} canReadAllDoctors: {}", user.getUsername(), canRead);
        return canRead;
    }

    /**
     * @param user - the user to check
     * @return true if the user is an admin or a doctor or a patient
     */
    public boolean canReadAllAppointments(final CustomUser user) {
        if (!this.isValidUser(user)) return false;

        final boolean canRead = user.isAdmin() || user.isDoctor() || user.isPatient();
        logger.debug("User {} canReadAllAppointments: {}", user.getUsername(), canRead);
        return canRead;
    }

    // -- Update authorization by ID

    /**
     * @param user     - the user to check
     * @param doctorId - the doctor to check
     * @return true if the user can update the doctor, false otherwise
     */
    public boolean canUpdateDoctor(final CustomUser user, @NotNull final Integer doctorId) {
        if (!this.isValidUser(user)) return false;

        final boolean canUpdate = this.canUpdateDoctor(user, this.getDoctorById(doctorId));
        logger.debug("User {} canUpdateDoctor {}: {}", user.getUsername(), doctorId, canUpdate);
        return canUpdate;
    }

    /**
     * @param user      - the user to check
     * @param patientId - the patient to check
     * @return true if the user can update the patient, false otherwise
     */
    public boolean canUpdatePatient(final CustomUser user, @NotNull final Integer patientId) {
        if (!this.isValidUser(user)) return false;

        final boolean canUpdate = this.canUpdatePatient(user, this.getPatientById(patientId));
        logger.debug("User {} canUpdatePatient {}: {}", user.getUsername(), patientId, canUpdate);
        return canUpdate;
    }

    /**
     * @param user          - the user to check
     * @param appointmentId - the appointment to check
     * @return true if the user can update the appointment, false otherwise
     */
    public boolean canUpdateAppointment(final CustomUser user, @NotNull final Integer appointmentId) {
        if (!this.isValidUser(user)) return false;

        final boolean canUpdate = this.canUpdateOrDeleteAppointment(user, this.getAppointmentById(appointmentId));
        logger.debug("User {} canUpdateAppointment {}: {}", user.getUsername(), appointmentId, canUpdate);
        return canUpdate;
    }

    /**
     * @param user           - the user to check
     * @param prescriptionId - the prescription to check
     * @return true if the user can update the prescription, false otherwise
     */
    public boolean canUpdatePrescription(final CustomUser user, @NotNull final Integer prescriptionId) {
        if (!this.isValidUser(user)) return false;

        final boolean canUpdate = this.canUpdateOrDeletePrescription(user, this.getPrescriptionById(prescriptionId));
        logger.debug("User {} canUpdatePrescription {}: {}", user.getUsername(), prescriptionId, canUpdate);
        return canUpdate;
    }

    // -- Delete authorization by ID

    /**
     * @param user     - the user to check
     * @param doctorId - the doctor to check
     * @return true if the user can delete the doctor, false otherwise
     */
    public boolean canDeleteDoctor(final CustomUser user, @NotNull final Integer doctorId) {
        if (!this.isValidUser(user)) return false;

        final boolean canDelete = this.canDeleteDoctor(user, this.getDoctorById(doctorId));
        logger.debug("User {} canDeleteDoctor {}: {}", user.getUsername(), doctorId, canDelete);
        return canDelete;
    }

    /**
     * @param user      - the user to check
     * @param patientId - the patient to check
     * @return true if the user can delete the patient, false otherwise
     */
    public boolean canDeletePatient(final CustomUser user, @NotNull final Integer patientId) {
        if (!this.isValidUser(user)) return false;

        final boolean canDelete = this.canDeletePatient(user, this.getPatientById(patientId));
        logger.debug("User {} canDeletePatient {}: {}", user.getUsername(), patientId, canDelete);
        return canDelete;
    }

    /**
     * @param user          - the user to check
     * @param appointmentId - the appointment to check
     * @return true if the user can delete the appointment, false otherwise
     */
    public boolean canDeleteAppointment(final CustomUser user, @NotNull final Integer appointmentId) {
        if (!this.isValidUser(user)) return false;

        final boolean canDelete = this.canUpdateOrDeleteAppointment(user, this.getAppointmentById(appointmentId));
        logger.debug("User {} canDeleteAppointment {}: {}", user.getUsername(), appointmentId, canDelete);
        return canDelete;
    }

    /**
     * @param user           - the user to check
     * @param prescriptionId - the prescription to check
     * @return true if the user can delete the prescription, false otherwise
     */
    public boolean canDeletePrescription(final CustomUser user, @NotNull final Integer prescriptionId) {
        if (!this.isValidUser(user)) return false;

        final boolean canDelete = this.canUpdateOrDeletePrescription(user, this.getPrescriptionById(prescriptionId));
        logger.debug("User {} canDeletePrescription {}: {}", user.getUsername(), prescriptionId, canDelete);
        return canDelete;
    }
}