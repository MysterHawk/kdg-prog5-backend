package be.kdg.prog5.hcs.repository;

import be.kdg.prog5.hcs.TestHelper;
import be.kdg.prog5.hcs.domain.*;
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
    private List<List<Prescription>> ListPrescriptions = new ArrayList<>();

    @BeforeEach
    void setUp() {
        this.patients = testHelper.createPatients();
        this.doctors = testHelper.createDoctors();
        this.appointments = testHelper.createAppointments(doctors, patients);
        this.ListPrescriptions = testHelper.createPrescriptions(appointments);
    }

    @AfterEach
    void tearDown() {
        testHelper.cleanUp();
    }

    @Test
    void shouldRetrieveAppointmentWithAssociatedEntities() {
        // Arrange
        final Doctor doctor = doctors.getFirst();
        final Patient patient = patients.getFirst();
        final List<Prescription> prescription = ListPrescriptions.getFirst();

        final Appointment fetchedAppointment  = appointmentRepository.searchAllAppointments(doctor.getName()).getFirst();

        // Assert
        assertEquals(doctor, fetchedAppointment.getDoctor());
        assertEquals(patient, fetchedAppointment.getPatient());
        // I had to use hashset because order matters in equals of list
        assertEquals(new HashSet<>(prescription), new HashSet<>(fetchedAppointment.getPrescriptions()));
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
        final Executable action = () -> appointmentRepository.save(invalidAppointment);

        // Assert
        assertThrows(DataIntegrityViolationException.class, action);
    }

    @Test
    void shouldDeleteAppointment() {
        // Arrange
        final Appointment appointment = appointments.getFirst();
        final Appointment toBeDeleted = appointmentRepository.findById(appointment.getId()).orElseThrow();

        // Act
        appointmentRepository.delete(toBeDeleted);

        // Assert
        // Ensure that the appointment is deleted
        assertTrue(appointmentRepository.findById(toBeDeleted.getId()).isEmpty());
        assertTrue(prescriptionRepository.findByAppointment(toBeDeleted).isEmpty());
        // Ensure that the associated entities are not deleted
        assertEquals(TOTAL_DOCTORS, doctorRepository.findAll().size());
        assertEquals(TOTAL_PATIENTS, patientRepository.findAll().size());
    }
}
