package be.kdg.prog5.hcs.service;

import be.kdg.prog5.hcs.domain.Appointment;
import be.kdg.prog5.hcs.domain.Doctor;
import be.kdg.prog5.hcs.domain.Patient;
import be.kdg.prog5.hcs.domain.Prescription;
import be.kdg.prog5.hcs.domain.enums.AuthorizationType;
import be.kdg.prog5.hcs.domain.exception.ConflictException;
import be.kdg.prog5.hcs.domain.exception.NotFoundException;
import be.kdg.prog5.hcs.repository.AppointmentRepository;
import be.kdg.prog5.hcs.repository.DoctorRepository;
import be.kdg.prog5.hcs.repository.PatientRepository;
import be.kdg.prog5.hcs.repository.PrescriptionRepository;
import be.kdg.prog5.hcs.security.CustomUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class AuthorizationService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AuthorizationService.class);

    private final PatientRepository patientRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;

    public AuthorizationService(PatientRepository patientRepository, PrescriptionRepository prescriptionRepository,
                                AppointmentRepository appointmentRepository, DoctorRepository doctorRepository) {
        this.patientRepository = patientRepository;
        this.prescriptionRepository = prescriptionRepository;
        this.appointmentRepository = appointmentRepository;
        this.doctorRepository = doctorRepository;
    }

    // -- Generic entity retrieval with exception handling
    private Doctor getDoctorById(int doctorId) {
        return doctorRepository.findById(doctorId)
                .orElseThrow(() -> NotFoundException.forDoctor(doctorId));
    }

    private Patient getPatientById(int patientId) {
        return patientRepository.findById(patientId)
                .orElseThrow(() -> NotFoundException.forPatient(patientId));
    }

    private Appointment getAppointmentById(int appointmentId) {
        return appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> NotFoundException.forAppointment(appointmentId));
    }

    private Prescription getPrescriptionById(int prescriptionId) {
        return prescriptionRepository.findById(prescriptionId)
                .orElseThrow(() -> NotFoundException.forPrescription(prescriptionId));
    }

    // -- Null safety helpers
    private boolean isValidUser(CustomUser user) {
        if (user == null) {
            LOGGER.warn("Authorization check attempted with null user");
            return false;
        }
        return true;
    }

    private boolean isValidEntity(Object entity) {
        return entity != null;
    }

    // -- Ownership check helpers
    private boolean isDoctorOwner(CustomUser user, Doctor doctor) {
        return user.isDoctor() && doctor.getId().equals(user.getDoctor_id());
    }

    private boolean isPatientOwner(CustomUser user, Patient patient) {
        return user.isPatient() && patient.getId().equals(user.getPatient_id());
    }

    private boolean isAppointmentDoctorOwner(CustomUser user, Appointment appointment) {
        return user.isDoctor() && appointment.getDoctor().getId().equals(user.getDoctor_id());
    }

    private boolean isAppointmentPatientOwner(CustomUser user, Appointment appointment) {
        return user.isPatient() && appointment.getPatient().getId().equals(user.getPatient_id());
    }

    private boolean isPrescriptionDoctorOwner(CustomUser user, Prescription prescription) {
        return user.isDoctor() && prescription.getAppointment().getDoctor().getId().equals(user.getDoctor_id());
    }

    private boolean isPrescriptionPatientOwner(CustomUser user, Prescription prescription) {
        return user.isPatient() && prescription.getAppointment().getPatient().getId().equals(user.getPatient_id());
    }

    // -- Conflict checks functions
    private void checkAppointmentConflict(Appointment appointment, AuthorizationType authorizationType) {
        if (authorizationType == AuthorizationType.DELETE) return;

        boolean hasConflict = appointmentRepository.findByDoctorAndPatientAndDateAppointmentAndLocation(
                appointment.getDoctor(),
                appointment.getPatient(),
                appointment.getDateAppointment(),
                appointment.getLocation()
        ).map(existingAppointment -> switch (authorizationType) {
            case CREATE -> true;
            case UPDATE -> !existingAppointment.getId().equals(appointment.getId());
            default -> throw new IllegalArgumentException("Invalid authorization type for appointment conflict");
        }).orElse(false);

        if (hasConflict) {
            throw ConflictException.forAppointment();
        }
    }

    private void checkPrescriptionConflict(Prescription prescription, AuthorizationType authorizationType) {
        if (authorizationType == AuthorizationType.DELETE) return;

        boolean hasConflict = prescriptionRepository.findByAppointmentAndPrescriptionTypeAndQuantityAndNameAndDescription(
                prescription.getAppointment(),
                prescription.getPrescriptionType(),
                prescription.getQuantity(),
                prescription.getName(),
                prescription.getDescription()
        ).map(existingPrescription -> switch (authorizationType) {
            case CREATE -> true;
            case UPDATE -> !existingPrescription.getId().equals(prescription.getId());
            default -> throw new IllegalArgumentException("Invalid authorization type for prescription conflict");
        }).orElse(false);

        if (hasConflict) {
            throw ConflictException.forPrescription();
        }
    }

    private void checkDoctorEmailConflict(Doctor doctor) {
        doctorRepository.findByEmail(doctor.getEmail())
                .filter(d -> !d.getId().equals(doctor.getId()))
                .ifPresent(d -> {
                    throw ConflictException.forDoctorEmail(doctor.getEmail());
                });
    }

    private void checkPatientEmailConflict(Patient patient) {
        patientRepository.findByEmail(patient.getEmail())
                .filter(p -> !p.getId().equals(patient.getId()))
                .ifPresent(p -> {
                    throw ConflictException.forPatientEmail(patient.getEmail());
                });
    }

    // -- Core authorization logic
    private boolean canUpdateOrDeleteAppointment(CustomUser user, Appointment appointment, AuthorizationType authorizationType) {
        if (!isValidEntity(appointment)) return false;

        checkAppointmentConflict(appointment, authorizationType);

        if (user.isAdmin()) return true;
        if (user.isDoctor()) return isAppointmentDoctorOwner(user, appointment);

        return false;
    }

    private boolean canUpdateOrDeletePrescription(CustomUser user, Prescription prescription, AuthorizationType authorizationType) {
        if (!isValidEntity(prescription)) return false;

        checkPrescriptionConflict(prescription, authorizationType);

        if (user.isAdmin()) return true;
        if (user.isDoctor()) return isPrescriptionDoctorOwner(user, prescription);

        return false;
    }

    private boolean canUpdateDoctor(CustomUser user, Doctor doctor) {
        if (!isValidEntity(doctor)) return false;

        checkDoctorEmailConflict(doctor);

        if (user.isAdmin()) return true;
        if (user.isDoctor()) return isDoctorOwner(user, doctor);

        return false;
    }

    private boolean canUpdatePatient(CustomUser user, Patient patient) {
        if (!isValidEntity(patient)) return false;

        checkPatientEmailConflict(patient);

        if (user.isAdmin()) return true;
        if (user.isDoctor()) return true;
        if (user.isPatient()) return isPatientOwner(user, patient);

        return false;
    }

    // -- Delete authorization (admin only)
    public boolean canDeleteDoctor(CustomUser user, Doctor doctor) {
        return isValidEntity(doctor) && user.isAdmin();
    }

    public boolean canDeletePatient(CustomUser user, Patient patient) {
        return isValidEntity(patient) && user.isAdmin();
    }

    // -- Create authorization
    public boolean canCreateDoctor(CustomUser user) {
        if (!isValidUser(user)) return false;

        boolean canCreate = user.isAdmin();
        LOGGER.debug("User {} canCreateDoctor: {}", user.getUsername(), canCreate);
        return canCreate;
    }

    public boolean canCreatePatient(CustomUser user) {
        if (!isValidUser(user)) return false;

        boolean canCreate = user.isAdmin() || user.isDoctor();
        LOGGER.debug("User {} canCreatePatient: {}", user.getUsername(), canCreate);
        return canCreate;
    }

    public boolean canCreateAppointment(CustomUser user) {
        if (!isValidUser(user)) return false;

        boolean canCreate = user.isAdmin() || user.isDoctor() || user.isPatient();
        LOGGER.debug("User {} canCreateAppointment: {}", user.getUsername(), canCreate);
        return canCreate;
    }

    public boolean canCreatePrescription(CustomUser user) {
        if (!isValidUser(user)) return false;

        boolean canCreate = user.isAdmin() || user.isDoctor();
        LOGGER.debug("User {} canCreatePrescription: {}", user.getUsername(), canCreate);
        return canCreate;
    }

    // -- Read authorization
    public boolean canReadDoctor(CustomUser user, int doctorId) {
        if (!isValidUser(user)) return false;

        Doctor doctor = getDoctorById(doctorId);

        if (user.isAdmin() || user.isPatient()) {
            LOGGER.debug("User {} canReadDoctor {}: true (admin/patient)", user.getUsername(), doctorId);
            return true;
        }
        if (user.isDoctor()) {
            boolean canRead = isDoctorOwner(user, doctor);
            LOGGER.debug("User {} canReadDoctor {}: {} (ownership check)", user.getUsername(), doctorId, canRead);
            return canRead;
        }

        LOGGER.debug("User {} canReadDoctor {}: false", user.getUsername(), doctorId);
        return false;
    }

    public boolean canReadPatient(CustomUser user, int patientId) {
        if (!isValidUser(user)) return false;

        Patient patient = getPatientById(patientId);

        if (user.isAdmin() || user.isDoctor()) {
            LOGGER.debug("User {} canReadPatient {}: true (admin/doctor)", user.getUsername(), patientId);
            return true;
        }
        if (user.isPatient()) {
            boolean canRead = isPatientOwner(user, patient);
            LOGGER.debug("User {} canReadPatient {}: {} (ownership check)", user.getUsername(), patientId, canRead);
            return canRead;
        }

        LOGGER.debug("User {} canReadPatient {}: false", user.getUsername(), patientId);
        return false;
    }

    public boolean canReadAppointment(CustomUser user, int appointmentId) {
        if (!isValidUser(user)) return false;

        Appointment appointment = getAppointmentById(appointmentId);

        if (user.isAdmin()) {
            LOGGER.debug("User {} canReadAppointment {}: true (admin)", user.getUsername(), appointmentId);
            return true;
        }
        if (user.isDoctor()) {
            boolean canRead = isAppointmentDoctorOwner(user, appointment);
            LOGGER.debug("User {} canReadAppointment {}: {} (doctor ownership)", user.getUsername(), appointmentId, canRead);
            return canRead;
        }
        if (user.isPatient()) {
            boolean canRead = isAppointmentPatientOwner(user, appointment);
            LOGGER.debug("User {} canReadAppointment {}: {} (patient ownership)", user.getUsername(), appointmentId, canRead);
            return canRead;
        }

        LOGGER.debug("User {} canReadAppointment {}: false", user.getUsername(), appointmentId);
        return false;
    }

    public boolean canReadPrescription(CustomUser user, int prescriptionId) {
        if (!isValidUser(user)) return false;

        Prescription prescription = getPrescriptionById(prescriptionId);

        if (user.isAdmin()) {
            LOGGER.debug("User {} canReadPrescription {}: true (admin)", user.getUsername(), prescriptionId);
            return true;
        }
        if (user.isDoctor()) {
            boolean canRead = isPrescriptionDoctorOwner(user, prescription);
            LOGGER.debug("User {} canReadPrescription {}: {} (doctor ownership)", user.getUsername(), prescriptionId, canRead);
            return canRead;
        }
        if (user.isPatient()) {
            boolean canRead = isPrescriptionPatientOwner(user, prescription);
            LOGGER.debug("User {} canReadPrescription {}: {} (patient ownership)", user.getUsername(), prescriptionId, canRead);
            return canRead;
        }

        LOGGER.debug("User {} canReadPrescription {}: false", user.getUsername(), prescriptionId);
        return false;
    }

    public boolean canReadAllPatients(CustomUser user) {
        if (!isValidUser(user)) return false;

        boolean canRead = user.isAdmin() || user.isDoctor();
        LOGGER.debug("User {} canReadAllPatients: {}", user.getUsername(), canRead);
        return canRead;
    }

    public boolean canReadAllDoctors(CustomUser user) {
        if (!isValidUser(user)) return false;

        boolean canRead = user.isAdmin() || user.isPatient();
        LOGGER.debug("User {} canReadAllDoctors: {}", user.getUsername(), canRead);
        return canRead;
    }

    public boolean canReadAllAppointments(CustomUser user) {
        if (!isValidUser(user)) return false;

        boolean canRead = user.isAdmin() || user.isDoctor() || user.isPatient();
        LOGGER.debug("User {} canReadAllAppointments: {}", user.getUsername(), canRead);
        return canRead;
    }

    // -- Update authorization by ID
    public boolean canUpdateDoctor(CustomUser user, int doctorId) {
        if (!isValidUser(user)) return false;

        boolean canUpdate = canUpdateDoctor(user, getDoctorById(doctorId));
        LOGGER.debug("User {} canUpdateDoctor {}: {}", user.getUsername(), doctorId, canUpdate);
        return canUpdate;
    }

    public boolean canUpdatePatient(CustomUser user, int patientId) {
        if (!isValidUser(user)) return false;

        boolean canUpdate = canUpdatePatient(user, getPatientById(patientId));
        LOGGER.debug("User {} canUpdatePatient {}: {}", user.getUsername(), patientId, canUpdate);
        return canUpdate;
    }

    public boolean canUpdateAppointment(CustomUser user, int appointmentId) {
        if (!isValidUser(user)) return false;

        boolean canUpdate = canUpdateOrDeleteAppointment(user, getAppointmentById(appointmentId), AuthorizationType.UPDATE);
        LOGGER.debug("User {} canUpdateAppointment {}: {}", user.getUsername(), appointmentId, canUpdate);
        return canUpdate;
    }

    public boolean canUpdatePrescription(CustomUser user, int prescriptionId) {
        if (!isValidUser(user)) return false;

        boolean canUpdate = canUpdateOrDeletePrescription(user, getPrescriptionById(prescriptionId), AuthorizationType.UPDATE);
        LOGGER.debug("User {} canUpdatePrescription {}: {}", user.getUsername(), prescriptionId, canUpdate);
        return canUpdate;
    }

    // -- Delete authorization by ID
    public boolean canDeleteDoctor(CustomUser user, int doctorId) {
        if (!isValidUser(user)) return false;

        boolean canDelete = canDeleteDoctor(user, getDoctorById(doctorId));
        LOGGER.debug("User {} canDeleteDoctor {}: {}", user.getUsername(), doctorId, canDelete);
        return canDelete;
    }

    public boolean canDeletePatient(CustomUser user, int patientId) {
        if (!isValidUser(user)) return false;

        boolean canDelete = canDeletePatient(user, getPatientById(patientId));
        LOGGER.debug("User {} canDeletePatient {}: {}", user.getUsername(), patientId, canDelete);
        return canDelete;
    }

    public boolean canDeleteAppointment(CustomUser user, int appointmentId) {
        if (!isValidUser(user)) return false;

        boolean canDelete = canUpdateOrDeleteAppointment(user, getAppointmentById(appointmentId), AuthorizationType.DELETE);
        LOGGER.debug("User {} canDeleteAppointment {}: {}", user.getUsername(), appointmentId, canDelete);
        return canDelete;
    }

    public boolean canDeletePrescription(CustomUser user, int prescriptionId) {
        if (!isValidUser(user)) return false;

        boolean canDelete = canUpdateOrDeletePrescription(user, getPrescriptionById(prescriptionId), AuthorizationType.DELETE);
        LOGGER.debug("User {} canDeletePrescription {}: {}", user.getUsername(), prescriptionId, canDelete);
        return canDelete;
    }
}