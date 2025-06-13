package be.kdg.prog5.hcs.repository;

import be.kdg.prog5.hcs.TestHelper;
import be.kdg.prog5.hcs.domain.Appointment;
import be.kdg.prog5.hcs.domain.Doctor;
import be.kdg.prog5.hcs.domain.Patient;
import be.kdg.prog5.hcs.domain.Prescription;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import static be.kdg.prog5.hcs.constants.AppointmentTestConstants.TOTAL_DOCTORS;
import static be.kdg.prog5.hcs.constants.AppointmentTestConstants.TOTAL_PATIENTS;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class AppointmentRepositoryTest {
    @Autowired
    private AppointmentRepository appointmentRepository;
    @Autowired
    private PatientRepository patientRepository;
    @Autowired
    private DoctorRepository doctorRepository;
    @Autowired
    private PrescriptionRepository prescriptionRepository;
    @Autowired
    private TestHelper testHelper;

    private List<Appointment> appointments = new ArrayList<>();
    private List<Patient> patients = new ArrayList<>();
    private List<Doctor> doctors = new ArrayList<>();
    private List<List<Prescription>> listPrescriptions = new ArrayList<>();

    @BeforeEach
    void setUp() {
        this.patients = this.testHelper.createPatients();
        this.doctors = this.testHelper.createDoctors();
        this.appointments = this.testHelper.createAppointments(this.doctors, this.patients);
        this.listPrescriptions = this.testHelper.createPrescriptions(this.appointments);
    }

    @AfterEach
    void tearDown() {
        this.testHelper.cleanUp();
    }

    @Test
    void shouldRetrieveAppointmentWithAssociatedDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final Appointment fetchedAppointment = this.appointmentRepository.searchAllAppointments(doctor.getName()).getFirst();

        // Assert
        assertEquals(doctor, fetchedAppointment.getDoctor(), "should retrieve appointment with associated doctor");
    }

    @Test
    void shouldRetrieveAppointmentWithAssociatedPatient() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final Patient patient = this.patients.getFirst();
        final Appointment fetchedAppointment = this.appointmentRepository.searchAllAppointments(doctor.getName()).getFirst();

        // Assert
        assertEquals(patient, fetchedAppointment.getPatient(), "should retrieve appointment with associated patient");
    }

    @Test
    void shouldRetrieveAppointmentWithAssociatedPrescriptions() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final List<Prescription> prescription = this.listPrescriptions.getFirst();
        final Appointment fetchedAppointment = this.appointmentRepository.searchAllAppointments(doctor.getName()).getFirst();

        // Assert
        // Using HashSet because order matters in equals of a list
        assertEquals(new HashSet<>(prescription), new HashSet<>(fetchedAppointment.getPrescriptions()),
                "should retrieve appointment with associated prescriptions");
    }

    @Test
    void shouldNotAllowCreationAppointmentWithoutDoctorPatientDateAppointment() {
        // Arrange
        final Appointment invalidAppointment = new Appointment(
                null,
                null,
                null,
                null,
                null,
                "room 202"
        );

        // Act
        final Executable action = () -> this.appointmentRepository.save(invalidAppointment);

        // Assert
        assertThrows(DataIntegrityViolationException.class, action, "should not allow creation of appointment without doctor, patient, date or prescriptions");
    }

    @Test
    void shouldDeleteAppointment() {
        // Arrange
        final Appointment appointment = this.appointments.getFirst();
        final Appointment toBeDeleted = this.appointmentRepository.findById(appointment.getId()).orElseThrow();

        // Act
        this.appointmentRepository.delete(toBeDeleted);

        // Assert
        assertAll("Appointment deletion verification",
                () -> assertTrue(this.appointmentRepository.findById(toBeDeleted.getId()).isEmpty(),
                        "should delete appointment"),
                () -> assertTrue(this.prescriptionRepository.findByAppointment(toBeDeleted).isEmpty(),
                        "should delete prescriptions associated with appointment"),
                () -> assertEquals(TOTAL_DOCTORS, this.doctorRepository.findAll().size(),
                        "should not delete associated doctor"),
                () -> assertEquals(TOTAL_PATIENTS, this.patientRepository.findAll().size(),
                        "should not delete associated patient")
        );
    }
}
