package be.kdg.prog5.hcs.service;

import be.kdg.prog5.hcs.TestHelper;
import be.kdg.prog5.hcs.domain.*;
import be.kdg.prog5.hcs.domain.exception.NotFoundException;
import be.kdg.prog5.hcs.repository.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.TestExecutionEvent;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.context.ActiveProfiles;


import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import static be.kdg.prog5.hcs.TestHelper.*;
import static be.kdg.prog5.hcs.constants.AppointmentTestConstants.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class AppointmentServiceTest {
    @Autowired
    private AppointmentService appointmentService;
    @Autowired
    private AppointmentRepository appointmentRepository;
    @Autowired
    private TestHelper testHelper;

    private List<Appointment> appointments = new ArrayList<>();
    private List<Doctor> doctors = new ArrayList<>();
    private List<Patient> patients = new ArrayList<>();

    @BeforeEach
    void setUp() {
        this.patients = testHelper.createPatients();
        this.doctors = testHelper.createDoctors();
        testHelper.createUserAdmin();
        this.appointments = testHelper.createAppointments(doctors, patients);
    }

    @AfterEach
    void tearDown() {
        testHelper.cleanUp();
    }

    // - Admin tests on search Appointments

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotSearchAppointmentsWithNullParameters() {
        // Act
        final Executable action = () -> appointmentService.searchAppointments(null);
        // Assert
        assertThrows(IllegalArgumentException.class, action);
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAllAppointmentsAsAdmin() {
        // Arrange
        final List<Appointment> toBeFound = this.appointmentRepository.findAll();

        // Act
        final List<Appointment> appointments = appointmentService.searchAppointments("");

        // Assert
        assertEquals(TOTAL_APPOINTMENTS, appointments.size());
        assertEquals(new HashSet<>(toBeFound), new HashSet<>(appointments));
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByPatientNameAsAdmin() {
        // Arrange
        final Patient patient = this.patients.getFirst();

        final List<Appointment> expected = appointmentRepository.findAllByPatientName(patient.getName());

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(patient.getName());

        // Assert
        assertEquals(TOTAL_PATIENTS, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByPatientSurnameAsAdmin() {
        // Arrange
        final Patient patient = this.patients.get(1);

        final List<Appointment> expected = appointmentRepository.findAllByPatientSurname(patient.getSurname());

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(patient.getSurname());

        // Assert
        assertEquals(APPOINTMENTS_SECOND_PATIENT, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByPatientEmailAsAdmin() {
        // Arrange
        final Patient patient = this.patients.getLast();

        final List<Appointment> expected = appointmentRepository.findAllByPatientEmail(patient.getEmail());

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(patient.getEmail());

        // Assert
        assertEquals(APPOINTMENTS_THIRD_PATIENT, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByDoctorNameAsAdmin() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();

        final List<Appointment> expected = appointmentRepository.findAllByDoctorName(doctor.getName());

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(doctor.getName());

        // Assert
        assertEquals(APPOINTMENTS_PER_DOCTOR, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByDoctorSurnameAsAdmin() {
        // Arrange
        final Doctor doctor = this.doctors.get(1);

        final List<Appointment> expected = appointmentRepository.findAllByDoctorSurname(doctor.getSurname());

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(doctor.getSurname());

        // Assert
        assertEquals(APPOINTMENTS_PER_DOCTOR, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByDoctorEmailAsAdmin() {
        // Arrange
        final Doctor doctor = this.doctors.get(2);

        final List<Appointment> expected = appointmentRepository.findAllByDoctorEmail(doctor.getEmail());

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(doctor.getEmail());

        // Assert
        assertEquals(APPOINTMENTS_PER_DOCTOR, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByPatientFullNameAsAdmin() {
        // Arrange
        final Patient patient = this.patients.getFirst();

        final List<Appointment> expected = appointmentRepository
                .findAllByPatientNameAndPatientSurname(patient.getName(), patient.getSurname());

        // Act
        final List<Appointment> actual = appointmentService
                .searchAppointments(patient.getName() + " " + patient.getSurname());

        // Assert
        assertEquals(APPOINTMENTS_FIRST_PATIENT, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByDoctorFullNameAsAdmin() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();

        final List<Appointment> expected = appointmentRepository
                .findAllByDoctorNameAndDoctorSurname(doctor.getName(), doctor.getSurname());

        // Act
        final List<Appointment> actual = appointmentService
                .searchAppointments(doctor.getName() + " " + doctor.getSurname());

        // Assert
        assertEquals(APPOINTMENTS_PER_DOCTOR, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByCurrentDateAsAdmin() {
        // Arrange
        final String date = testHelper.getCurrentDate();

        final List<Appointment> expected = appointmentRepository.findByDateAppointment(date);

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(date);

        // Assert
        assertEquals(TOTAL_APPOINTMENTS, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByCurrentYearAsAdmin() {
        // Arrange
        final String year = testHelper.getCurrentYear();

        final List<Appointment> expected = appointmentRepository.findByYear(year);

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(year);

        // Assert
        assertEquals(TOTAL_APPOINTMENTS, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByCurrentTimeAsAdmin() {
        // Arrange
        final String time = testHelper.getCurrentTime();

        final List<Appointment> expected = appointmentRepository.findByTime(time);

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(time);

        // Assert
        assertEquals(TOTAL_APPOINTMENTS, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByLocationAsAdmin() {
        // Arrange
        final String location = this.appointments.getFirst().getLocation();

        final List<Appointment> expected = appointmentRepository.findByLocation(location);

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(location);

        // Assert
        assertEquals(APPOINTMENT_PER_LOCATION, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAnAppointmentAsAdmin() {
        // Act
        final List<Appointment> appointments = appointmentService.searchAppointments("asd");

        // Assert
        assertTrue(appointments.isEmpty());
    }

    // -- Doctor tests on searching appointments --

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAllAppointmentConnectedToDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();

        final List<Appointment> toBeFound = appointmentRepository.getAppointmentByDoctor(doctor);

        // Act
        final List<Appointment> appointments = appointmentService.searchAppointments("");

        // Assert
        assertEquals(APPOINTMENTS_PER_DOCTOR, appointments.size());
        assertEquals(new HashSet<>(toBeFound), new HashSet<>(appointments));
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByPatientNameAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final Patient patient = this.patients.getFirst();

        // Get the appointments from the repository related to a patient name and doctor to be compared
        final List<Appointment> expected = appointmentRepository.findAllByPatientNameAndDoctor(patient.getName(), doctor);

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(patient.getName());

        // Assert
        assertEquals(SINGLE_APPOINTMENT, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByPatientNameAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final Patient patient = this.patients.getLast();

        // Get the appointments from the repository related to a patient name and doctor to be compared
        final List<Appointment> expected = appointmentRepository.findAllByPatientNameAndDoctor(patient.getName(), doctor);

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(patient.getName());

        // Assert
        assertTrue(actual.isEmpty());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByPatientSurnameAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final Patient patient = this.patients.getFirst();

        final List<Appointment> expected = appointmentRepository
                .findAllByPatientSurnameAndDoctor(patient.getSurname(), doctor);

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(patient.getSurname());

        // Assert
        assertEquals(SINGLE_APPOINTMENT, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByPatientSurnameAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final Patient patient = this.patients.getLast();

        final List<Appointment> expected = appointmentRepository
                .findAllByPatientSurnameAndDoctor(patient.getSurname(), doctor);

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(patient.getSurname());

        // Assert
        assertTrue(actual.isEmpty());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByPatientEmailAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final Patient patient = this.patients.getFirst();

        final List<Appointment> expected = appointmentRepository.findAllByPatientEmailAndDoctor(patient.getEmail(), doctor);

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(patient.getEmail());

        // Assert
        assertEquals(SINGLE_APPOINTMENT, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByPatientEmailAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final Patient patient = this.patients.getLast();

        final List<Appointment> expected = appointmentRepository.findAllByPatientEmailAndDoctor(patient.getEmail(), doctor);

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(patient.getEmail());

        // Assert
        assertTrue(actual.isEmpty());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByDoctorNameAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final List<Appointment> expected = appointmentRepository.findAllByDoctorNameAndDoctor(doctor.getName(), doctor);

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(doctor.getName());

        // Assert
        assertEquals(APPOINTMENTS_PER_DOCTOR, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByDoctorNameAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final Doctor anotherDoctor = this.doctors.getLast();

        final List<Appointment> expected = appointmentRepository.findAllByDoctorNameAndDoctor(anotherDoctor.getName(), doctor);

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(anotherDoctor.getName());

        // Assert
        assertTrue(actual.isEmpty());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByDoctorSurnameAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final List<Appointment> expected = appointmentRepository.findAllByDoctorSurnameAndDoctor(doctor.getSurname(), doctor);

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(doctor.getSurname());

        // Assert
        assertEquals(APPOINTMENTS_PER_DOCTOR, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByDoctorSurnameAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final Doctor anotherDoctor = this.doctors.getLast();

        final List<Appointment> expected = appointmentRepository.findAllByDoctorSurnameAndDoctor(anotherDoctor.getSurname(), doctor);

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(anotherDoctor.getSurname());

        // Assert
        assertTrue(actual.isEmpty());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByDoctorEmailAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final List<Appointment> expected = appointmentRepository.findAllByDoctorEmailAndDoctor(doctor.getEmail(), doctor);

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(doctor.getEmail());

        // Assert
        assertEquals(APPOINTMENTS_PER_DOCTOR, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByDoctorEmailAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final Doctor anotherDoctor = this.doctors.getLast();

        final List<Appointment> expected = appointmentRepository.findAllByDoctorEmailAndDoctor(anotherDoctor.getEmail(), doctor);

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(anotherDoctor.getEmail());

        // Assert
        assertTrue(actual.isEmpty());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByPatientFullNameAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final Patient patient = this.patients.getFirst();

        final List<Appointment> expected = appointmentRepository
                .findAllByPatientNameAndPatientSurnameAndDoctor(patient.getName(), patient.getSurname(), doctor);

        // Act
        final List<Appointment> actual = appointmentService
                .searchAppointments(patient.getName() + " " + patient.getSurname());

        // Assert
        assertEquals(SINGLE_APPOINTMENT, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByPatientFullNameAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final Patient patient = this.patients.getLast();

        final List<Appointment> expected = appointmentRepository
                .findAllByPatientNameAndPatientSurnameAndDoctor(patient.getName(), patient.getSurname(), doctor);

        // Act
        final List<Appointment> actual = appointmentService
                .searchAppointments(patient.getName() + " " + patient.getSurname());

        // Assert
        assertTrue(actual.isEmpty());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByDoctorFullNameAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();

        final List<Appointment> expected = appointmentRepository
                .findAllByDoctorNameAndDoctorSurnameAndDoctor(doctor.getName(), doctor.getSurname(), doctor);

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(doctor.getName() + " " + doctor.getSurname());

        // Assert
        assertEquals(APPOINTMENTS_PER_DOCTOR, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByDoctorFullNameAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final Doctor anotherDoctor = this.doctors.getLast();

        final List<Appointment> expected = appointmentRepository
                .findAllByDoctorNameAndDoctorSurnameAndDoctor(anotherDoctor.getName(), anotherDoctor.getSurname(), doctor);

        // Act
        final List<Appointment> actual = appointmentService
                .searchAppointments(anotherDoctor.getName() + " " + anotherDoctor.getSurname());

        // Assert
        assertTrue(actual.isEmpty());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByCurrentDateAsDoctor() {
        // Arrange
        final String date = testHelper.getCurrentDate();
        final Doctor doctor = this.doctors.getFirst();

        final List<Appointment> expected = appointmentRepository.findByDateAppointmentAndDoctor(date, doctor);

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(date);

        // Assert
        assertEquals(APPOINTMENTS_PER_DOCTOR, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByCurrentYearAsDoctor() {
        // Arrange
        final String year = testHelper.getCurrentYear();
        final Doctor doctor = this.doctors.getFirst();

        final List<Appointment> expected = appointmentRepository.findByYearAndDoctor(year, doctor);

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(year);

        // Assert
        assertEquals(APPOINTMENTS_PER_DOCTOR, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByCurrentTimeAsDoctor() {
        // Arrange
        final String time = testHelper.getCurrentTime();
        final Doctor doctor = this.doctors.getFirst();

        final List<Appointment> expected = appointmentRepository.findByTimeAndDoctor(time, doctor);

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(time);

        // Assert
        assertEquals(APPOINTMENTS_PER_DOCTOR, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByLocationAsDoctor() {
        // Arrange
        final String location = this.appointments.getFirst().getLocation();
        final Doctor doctor = this.doctors.getFirst();

        final List<Appointment> expected = appointmentRepository.findByLocationAndDoctor(location, doctor);

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(location);

        // Assert
        assertEquals(APPOINTMENT_PER_LOCATION, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByLocationAsDoctor() {
        // Arrange
        final String location = this.appointments.getLast().getLocation();
        final Doctor doctor = this.doctors.getFirst();

        final List<Appointment> expected = appointmentRepository.findByLocationAndDoctor(location, doctor);

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(location);

        // Assert
        assertTrue(actual.isEmpty());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAnAppointmentAsDoctor() {
        // Act
        final List<Appointment> appointments = appointmentService.searchAppointments("asd");

        // Assert
        assertTrue(appointments.isEmpty());
    }

    // -- Patient tests on appointment search --

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAllAppointmentConnectedToPatient() {
        // Arrange
        final Patient patient = this.patients.getFirst();

        final List<Appointment> toBeFound = appointmentRepository
                .getAppointmentByPatient(patient);

        // Act
        final List<Appointment> appointments = appointmentService.searchAppointments("");

        // Assert
        assertEquals(APPOINTMENTS_FIRST_PATIENT, appointments.size());
        assertEquals(new HashSet<>(toBeFound), new HashSet<>(appointments));
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByPatientNameAsPatient() {
        // Arrange
        final Patient patient = this.patients.getFirst();

        final List<Appointment> expected = appointmentRepository.findAllByPatientNameAndPatient(patient.getName(), patient);

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(patient.getName());

        // Assert
        assertEquals(APPOINTMENTS_FIRST_PATIENT, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByPatientNameAsPatient() {
        // Arrange
        final Patient patient = this.patients.getFirst();
        final Patient anotherPatient = this.patients.getLast();

        final List<Appointment> expected = appointmentRepository
                .findAllByPatientNameAndPatient(anotherPatient.getName(), patient);

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(anotherPatient.getName());

        // Assert
        assertTrue(actual.isEmpty());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByPatientSurnameAsPatient() {
        // Arrange
        final Patient patient = this.patients.getFirst();

        final List<Appointment> expected = appointmentRepository
                .findAllByPatientSurnameAndPatient(patient.getSurname(), patient);

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(patient.getSurname());

        // Assert
        assertEquals(APPOINTMENTS_FIRST_PATIENT, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByPatientSurnameAsPatient() {
        // Arrange
        final Patient patient = this.patients.getFirst();
        final Patient anotherPatient = this.patients.getLast();

        final List<Appointment> expected = appointmentRepository
                .findAllByPatientSurnameAndPatient(anotherPatient.getSurname(), patient);

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(anotherPatient.getSurname());

        // Assert
        assertTrue(actual.isEmpty());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByPatientEmailAsPatient() {
        // Arrange
        final Patient patient = this.patients.getFirst();

        final List<Appointment> expected = appointmentRepository
                .findAllByPatientEmailAndPatient(patient.getEmail(), patient);

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(patient.getEmail());

        // Assert
        assertEquals(APPOINTMENTS_FIRST_PATIENT, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByPatientEmailAsPatient() {
        // Arrange
        final Patient patient = this.patients.getFirst();
        final Patient anotherPatient = this.patients.getLast();

        final List<Appointment> expected = appointmentRepository
                .findAllByPatientEmailAndPatient(anotherPatient.getEmail(), patient);

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(anotherPatient.getEmail());

        // Assert
        assertTrue(actual.isEmpty());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByDoctorNameAsPatient() {
        // Arrange
        final Patient patient = this.patients.getFirst();
        final Doctor doctor = this.doctors.getFirst();

        final List<Appointment> expected = appointmentRepository.findAllByDoctorNameAndPatient(doctor.getName(), patient);

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(doctor.getName());

        // Assert
        assertEquals(SINGLE_APPOINTMENT, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByDoctorNameAsPatient() {
        // Arrange
        final Patient patient = this.patients.getFirst();
        final Doctor doctor = this.doctors.getLast();

        final List<Appointment> expected = appointmentRepository.findAllByDoctorNameAndPatient(doctor.getName(), patient);

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(doctor.getName());

        // Assert
        assertTrue(actual.isEmpty());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByDoctorSurnameAsPatient() {
        // Arrange
        final Patient patient = this.patients.getFirst();
        final Doctor doctor = this.doctors.getFirst();

        final List<Appointment> expected = appointmentRepository
                .findAllByDoctorSurnameAndPatient(doctor.getSurname(), patient);

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(doctor.getSurname());

        // Assert
        assertEquals(SINGLE_APPOINTMENT, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByDoctorSurnameAsPatient() {
        // Arrange
        final Patient patient = this.patients.getFirst();
        final Doctor doctor = this.doctors.getLast();

        final List<Appointment> expected = appointmentRepository
                .findAllByDoctorSurnameAndPatient(doctor.getSurname(), patient);

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(doctor.getSurname());

        // Assert
        assertTrue(actual.isEmpty());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByDoctorEmailAsPatient() {
        // Arrange
        final Patient patient = this.patients.getFirst();
        final Doctor doctor = this.doctors.getFirst();

        final List<Appointment> expected = appointmentRepository.findAllByDoctorEmailAndPatient(doctor.getEmail(), patient);

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(doctor.getEmail());

        // Assert
        assertEquals(SINGLE_APPOINTMENT, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByDoctorEmailAsPatient() {
        // Arrange
        final Patient patient = this.patients.getFirst();
        final Doctor doctor = this.doctors.getLast();

        final List<Appointment> expected = appointmentRepository.findAllByDoctorEmailAndPatient(doctor.getEmail(), patient);

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(doctor.getEmail());

        // Assert
        assertTrue(actual.isEmpty());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByPatientFullNameAsPatient() {
        // Arrange
        final Patient patient = this.patients.getFirst();

        final List<Appointment> expected = appointmentRepository
                .findAllByPatientNameAndPatientSurnameAndPatient(patient.getName(), patient.getSurname(), patient);

        // Act
        final List<Appointment> actual = appointmentService
                .searchAppointments(patient.getName() + " " + patient.getSurname());

        // Assert
        assertEquals(APPOINTMENTS_FIRST_PATIENT, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByPatientFullNameAsPatient() {
        // Arrange
        final Patient patient = this.patients.getFirst();
        final Patient anotherPatient = this.patients.getLast();

        final List<Appointment> expected = appointmentRepository
                .findAllByPatientNameAndPatientSurnameAndPatient(anotherPatient.getName(), anotherPatient.getSurname(), patient);

        // Act
        final List<Appointment> actual = appointmentService
                .searchAppointments(anotherPatient.getName() + " " + anotherPatient.getSurname());

        // Assert
        assertTrue(actual.isEmpty());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByDoctorFullNameAsPatient() {
        // Arrange
        final Patient patient = this.patients.getFirst();
        final Doctor doctor = this.doctors.getFirst();

        final List<Appointment> expected = appointmentRepository
                .findAllByDoctorNameAndDoctorSurnameAndPatient(doctor.getName(), doctor.getSurname(), patient);

        // Act
        final List<Appointment> actual = appointmentService
                .searchAppointments(doctor.getName() + " " + doctor.getSurname());

        // Assert
        assertEquals(SINGLE_APPOINTMENT, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByDoctorFullNameAsPatient() {
        // Arrange
        final Patient patient = this.patients.getFirst();
        final Doctor doctor = this.doctors.getLast();

        final List<Appointment> expected = appointmentRepository
                .findAllByDoctorNameAndDoctorSurnameAndPatient(doctor.getName(), doctor.getSurname(), patient);

        // Act
        final List<Appointment> actual = appointmentService
                .searchAppointments(doctor.getName() + " " + doctor.getSurname());

        // Assert
        assertTrue(actual.isEmpty());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByCurrentDateAsPatient() {
        // Arrange
        final String date = testHelper.getCurrentDate();
        final Patient patient = this.patients.getFirst();

        final List<Appointment> expected = appointmentRepository.findByDateAppointmentAndPatient(date, patient);

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(date);

        // Assert
        assertEquals(APPOINTMENTS_FIRST_PATIENT, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByCurrentYearAsPatient() {
        // Arrange
        final String year = testHelper.getCurrentYear();
        final Patient patient = this.patients.getFirst();

        final List<Appointment> expected = appointmentRepository.findByYearAndPatient(year, patient);

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(year);

        // Assert
        assertEquals(APPOINTMENTS_FIRST_PATIENT, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByCurrentTimeAsPatient() {
        // Arrange
        final String time = testHelper.getCurrentTime();
        final Patient patient = this.patients.getFirst();

        final List<Appointment> expected = appointmentRepository.findByTimeAndPatient(time, patient);

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(time);

        // Assert
        assertEquals(APPOINTMENTS_FIRST_PATIENT, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByLocationAsPatient() {
        // Arrange
        final String location = this.appointments.getFirst().getLocation();
        final Patient patient = this.patients.getFirst();

        final List<Appointment> expected = appointmentRepository.findByLocationAndPatient(location, patient);

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(location);

        // Assert
        assertEquals(SINGLE_APPOINTMENT, actual.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByLocationAsPatient() {
        // Arrange
        final String location = this.appointments.getLast().getLocation();
        final Patient patient = this.patients.getFirst();

        final List<Appointment> expected = appointmentRepository.findByLocationAndPatient(location, patient);

        // Act
        final List<Appointment> actual = appointmentService.searchAppointments(location);

        // Assert
        assertTrue(actual.isEmpty());
        assertEquals(new HashSet<>(expected), new HashSet<>(actual));
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAnAppointmentAsPatient() {
        // Act
        final List<Appointment> appointments = appointmentService.searchAppointments("asd");

        // Assert
        assertTrue(appointments.isEmpty());
    }

    @Test
    void shouldThrowAccessDeniedIfSearchAppointmentsWhenUserNotLoggedIn() {
        // Arrange
        SecurityContextHolder.clearContext();

        // Act
        final Executable action = () -> appointmentService.searchAppointments("");

        // Assert
        assertThrows(AccessDeniedException.class, action);
    }

    @Test
    void shouldThrowAccessDeniedIfUserNotLoggedInWhenGettingAppointmentById() {
        // Arrange
        SecurityContextHolder.clearContext();

        // Act
        final Executable action = () -> appointmentService.getAppointmentById(1);

        // Assert
        assertThrows(AccessDeniedException.class, action);
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldReturnNullWhenAppointmentIdIsNull() {
        // Act
        final Appointment appointment = appointmentService.getAppointmentById(null);

        // Assert
        assertNull(appointment);
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldThrowNotFoundExceptionWhenAppointmentIdIsZero() {
        // Act
        final Executable action = () -> appointmentService.getAppointmentById(0);

        // Assert
        assertThrows(NotFoundException.class, action);
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldBeAbleToFetchAllAppointmentsAsAdmin() {
        // Act & Assert
        assertAll(
                this.appointments.stream()
                        .map(app -> () -> assertDoesNotThrow(() -> {
                            Appointment appointment = appointmentService.getAppointmentById(app.getId());
                            assertNotNull(appointment);
                            assertEquals(app.getId(), appointment.getId());
                        }))
        );
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldAllowDoctorToFetchOwnAppointments() {
        // Arrange
        Doctor doctor = this.doctors.getFirst();

        List<Appointment> doctorAppointments = this.appointments.stream()
                .filter(app -> app.getDoctor().getId().equals(doctor.getId()))
                .toList();

        // Act & Assert
        assertAll(
                doctorAppointments.stream()
                        .map(app -> () -> assertDoesNotThrow(() -> {
                            Appointment appointment = appointmentService.getAppointmentById(app.getId());
                            assertNotNull(appointment);
                            assertEquals(app.getId(), appointment.getId());
                        }))
        );
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldDenyDoctorAccessToOthersAppointments() {
        // Arrange
        Doctor doctor = this.doctors.getFirst();

        List<Appointment> otherAppointments = this.appointments.stream()
                .filter(app -> !app.getDoctor().getId().equals(doctor.getId()))
                .toList();

        // Act & Assert
        assertAll(
                otherAppointments.stream()
                        .map(app -> () -> assertThrows(AccessDeniedException.class,
                                () -> appointmentService.getAppointmentById(app.getId())))
        );
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldAllowPatientToFetchOwnAppointments() {
        // Arrange
        Patient patient = this.patients.getFirst();

        List<Appointment> patientAppointments = this.appointments.stream()
                .filter(app -> app.getPatient().getId().equals(patient.getId()))
                .toList();

        // Act & Assert
        assertAll(
                patientAppointments.stream()
                        .map(app -> () -> assertDoesNotThrow(() -> {
                            Appointment appointment = appointmentService.getAppointmentById(app.getId());
                            assertNotNull(appointment);
                            assertEquals(app.getId(), appointment.getId());
                        }))
        );
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldDenyPatientAccessToOthersAppointments() {
        // Arrange
        Patient patient = this.patients.getFirst();

        List<Appointment> otherAppointments = this.appointments.stream()
                .filter(app -> !app.getPatient().getId().equals(patient.getId()))
                .toList();

        // Act & Assert
        assertAll(
                otherAppointments.stream()
                        .map(app -> () -> assertThrows(AccessDeniedException.class,
                                () -> appointmentService.getAppointmentById(app.getId())))
        );
    }
}