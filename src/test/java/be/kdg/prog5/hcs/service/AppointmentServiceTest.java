package be.kdg.prog5.hcs.service;

import be.kdg.prog5.hcs.TestHelper;
import be.kdg.prog5.hcs.domain.Appointment;
import be.kdg.prog5.hcs.domain.Doctor;
import be.kdg.prog5.hcs.domain.Patient;
import be.kdg.prog5.hcs.domain.exception.NotFoundException;
import be.kdg.prog5.hcs.repository.AppointmentRepository;
import be.kdg.prog5.hcs.security.CustomUser;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.TestExecutionEvent;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.context.ActiveProfiles;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.function.Function;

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
        this.patients = this.testHelper.createPatients();
        this.doctors = this.testHelper.createDoctors();
        this.testHelper.createUserAdmin();
        this.appointments = this.testHelper.createAppointments(this.doctors, this.patients);
    }

    @AfterEach
    void tearDown() {
        this.testHelper.cleanUp();
    }

    // helper functions
    private List<Appointment> searchAppointments(final String searchTerm) {
        // arrange
        final CustomUser userDetails = this.testHelper.getLoggedInUser();
        // Act
        return this.appointmentService.searchAppointments(
                searchTerm,
                userDetails.getRole(),
                userDetails.getDoctorId(),
                userDetails.getPatientId()
        );
    }

    private Appointment getAppointmentById(final Integer appointmentId) {
        final CustomUser userDetails = this.testHelper.getLoggedInUser();

        return this.appointmentService.getAppointmentById(
                appointmentId,
                userDetails.getRole(),
                userDetails.getDoctorId(),
                userDetails.getPatientId()
        );
    }

    private void assertAppointments(final List<Appointment> expected, final List<Appointment> actual, final Integer actualSize, final String description) {
        assertAll(description,
                () -> assertNotNull(expected, "The expected appointments should not be null"),
                () -> assertFalse(expected.isEmpty(), "The expected appointments should not be empty"),
                () -> assertNotNull(actual, "The actual appointments should not be null"),
                () -> assertFalse(actual.isEmpty(), "The actual appointments should not be empty"),
                () -> assertEquals(actualSize, actual.size(),
                        "The number of appointments should be " + TOTAL_APPOINTMENTS + " but was " + actual.size()),
                () -> assertEquals(new HashSet<>(expected), new HashSet<>(actual),
                        "The appointments should be equal")
        );
    }

    private void assertEmptyAppointments(final List<Appointment> expected, final List<Appointment> actual, final String description) {
        assertAll(description,
                () -> assertNotNull(expected, "The expected appointments should not be null"),
                () -> assertTrue(expected.isEmpty(), "The expected appointments should be empty"),
                () -> assertNotNull(actual, "The actual appointments should not be null"),
                () -> assertTrue(actual.isEmpty(), "The actual appointments should be empty"),
                () -> assertEquals(expected, actual, "The appointments should be both empty and equal")
        );
    }

    private void assertAppointmentNotFound(final Integer appointmentId) {
        assertThrows(NotFoundException.class,
                () -> this.getAppointmentById(appointmentId),
                "Appointment with ID " + appointmentId + " should not be found");
    }

    private void assertAppointmentFound(final Integer appointmentId) {
        assertDoesNotThrow(() -> {
            final Appointment appointmentFound = this.getAppointmentById(appointmentId);
            assertNotNull(appointmentFound, "The appointment should not be null");
            assertEquals(appointmentFound.getId(), appointmentId, "The appointment id should be " + appointmentId + " but was " + appointmentFound.getId());
        });
    }

    private void assertAccessToAppointments(List<Appointment> listAppointments, Function<Integer, Executable> appointmentAssertion) {
        final List<Executable> assertions = new ArrayList<>();

        // Pre-checks
        assertions.add(() -> assertNotNull(listAppointments, "The list of appointments should not be null"));
        assertions.add(() -> assertFalse(listAppointments.isEmpty(), "The list of appointments should not be empty"));

        // Dynamic checks
        assertions.addAll(listAppointments.stream()
                .map(app -> appointmentAssertion.apply(app.getId()))
                .toList());

        // Run all assertions at once
        assertAll(assertions);
    }


    // - Admin tests on search Appointments

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotSearchAppointmentsWithNullParameters() {
        // arrange and act
        final Executable action = () -> this.searchAppointments(null);
        // Assert
        assertThrows(ConstraintViolationException.class, action);
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAllAppointmentsAsAdmin() {
        // Arrange
        final List<Appointment> expected = this.appointmentRepository.findAll();
        // Act
        final List<Appointment> actual = this.searchAppointments("");
        // Assert
        this.assertAppointments(expected, actual, TOTAL_APPOINTMENTS, "Admin should find all appointments");
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByPatientNameAsAdmin() {
        // Arrange
        final Patient patient = this.patients.getFirst();
        // get all appointments by patient name
        final List<Appointment> expected = this.appointmentRepository.findAllByPatientName(patient.getName());
        // Act
        final List<Appointment> actual = this.searchAppointments(patient.getName());
        // Assert
        this.assertAppointments(expected, actual, APPOINTMENTS_FIRST_PATIENT, "Admin should find appointments by patient name");
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByPatientSurnameAsAdmin() {
        // Arrange
        final Patient patient = this.patients.get(1);
        // get all appointments by patient surname
        final List<Appointment> expected = this.appointmentRepository.findAllByPatientSurname(patient.getSurname());
        // Act
        final List<Appointment> actual = this.searchAppointments(patient.getSurname());
        // Assert
        this.assertAppointments(expected, actual, APPOINTMENTS_SECOND_PATIENT, "Admin should find appointments by patient surname");
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByPatientEmailAsAdmin() {
        // Arrange
        final Patient patient = this.patients.getLast();
        // get all appointments by patient email
        final List<Appointment> expected = this.appointmentRepository.findAllByPatientEmail(patient.getEmail());
        // Act
        final List<Appointment> actual = this.searchAppointments(patient.getEmail());
        // Assert
        this.assertAppointments(expected, actual, APPOINTMENTS_THIRD_PATIENT, "Admin should find appointments by patient email");
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByDoctorNameAsAdmin() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        // get all appointments by doctor name
        final List<Appointment> expected = this.appointmentRepository.findAllByDoctorName(doctor.getName());
        // Act
        final List<Appointment> actual = this.searchAppointments(doctor.getName());
        // Assert
        this.assertAppointments(expected, actual, APPOINTMENTS_PER_DOCTOR, "Admin should find appointments by doctor name");
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByDoctorSurnameAsAdmin() {
        // Arrange
        final Doctor doctor = this.doctors.get(1);
        // get all appointments by doctor surname
        final List<Appointment> expected = this.appointmentRepository.findAllByDoctorSurname(doctor.getSurname());
        // Act
        final List<Appointment> actual = this.searchAppointments(doctor.getSurname());
        // Assert
        this.assertAppointments(expected, actual, APPOINTMENTS_PER_DOCTOR, "Admin should find appointments by doctor surname");
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByDoctorEmailAsAdmin() {
        // Arrange
        final Doctor doctor = this.doctors.get(2);
        // get all appointments by doctor email
        final List<Appointment> expected = this.appointmentRepository.findAllByDoctorEmail(doctor.getEmail());
        // Act
        final List<Appointment> actual = this.searchAppointments(doctor.getEmail());
        // Assert
        this.assertAppointments(expected, actual, APPOINTMENTS_PER_DOCTOR, "Admin should find appointments by doctor email");
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByPatientFullNameAsAdmin() {
        // Arrange
        final Patient patient = this.patients.getFirst();
        // get all appointments by the patient full name
        final List<Appointment> expected = this.appointmentRepository
                .findAllByPatientNameAndPatientSurname(patient.getName(), patient.getSurname());
        // Act
        final List<Appointment> actual = this.searchAppointments(patient.getName() + " " + patient.getSurname());
        // Assert
        this.assertAppointments(expected, actual, APPOINTMENTS_FIRST_PATIENT, "Admin should find appointments by patient full name");
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByDoctorFullNameAsAdmin() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        // get all appointments by doctor full name
        final List<Appointment> expected = this.appointmentRepository
                .findAllByDoctorNameAndDoctorSurname(doctor.getName(), doctor.getSurname());
        // Act
        final List<Appointment> actual = this.searchAppointments(doctor.getName() + " " + doctor.getSurname());
        // Assert
        this.assertAppointments(expected, actual, APPOINTMENTS_PER_DOCTOR, "Admin should find appointments by doctor full name");
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByCurrentDateAsAdmin() {
        // Arrange
        final String date = this.testHelper.getCurrentDate();
        // get all appointments by date (dd-mm-YYYY)
        final List<Appointment> expected = this.appointmentRepository.findByDateAppointment(date);
        // Act
        final List<Appointment> actual = this.searchAppointments(date);
        // Assert
        this.assertAppointments(expected, actual, TOTAL_APPOINTMENTS, "Admin should find appointments by current date");
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByCurrentYearAsAdmin() {
        // Arrange
        final String year = this.testHelper.getCurrentYear();
        // get all appointments by year (YYYY)
        final List<Appointment> expected = this.appointmentRepository.findByYear(year);
        // Act
        final List<Appointment> actual = this.searchAppointments(year);
        // Assert
        this.assertAppointments(expected, actual, TOTAL_APPOINTMENTS, "Admin should find appointments by current year");
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByCurrentTimeAsAdmin() {
        // Arrange
        final String time = this.testHelper.getCurrentTime();
        // get all appointments by time (hh:mm)
        final List<Appointment> expected = this.appointmentRepository.findByTime(time);
        // Act
        final List<Appointment> actual = this.searchAppointments(time);
        // Assert
        this.assertAppointments(expected, actual, TOTAL_APPOINTMENTS, "Admin should find appointments by current time");
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByLocationAsAdmin() {
        // Arrange
        final String location = this.appointments.getFirst().getLocation();
        // get all appointments by location
        final List<Appointment> expected = this.appointmentRepository.findByLocation(location);
        // Act
        final List<Appointment> actual = this.searchAppointments(location);
        // Assert
        this.assertAppointments(expected, actual, APPOINTMENT_PER_LOCATION, "Admin should find appointments by location");
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAnAppointmentAsAdmin() {
        // Arrange
        final List<Appointment> expected = this.appointmentRepository.searchAllAppointments("zxczxc");
        // Act
        final List<Appointment> emptyAppointments = this.searchAppointments("zxczxc");
        // Assert
        this.assertEmptyAppointments(expected, emptyAppointments, "Admin should not find an appointment");
    }

    // -- Doctor tests on searching appointments --

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAllAppointmentConnectedToDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        // get all the doctor's appointments
        final List<Appointment> expected = this.appointmentRepository.getAppointmentByDoctor(doctor);
        // Act
        final List<Appointment> actual = this.searchAppointments("");
        // Assert
        this.assertAppointments(expected, actual, APPOINTMENTS_PER_DOCTOR, "Doctor should find all connected appointments");
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByPatientNameAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final Patient patient = this.patients.getFirst();
        // get all doctor's appointments with the patient name
        final List<Appointment> expected = this.appointmentRepository.findAllByPatientNameAndDoctor(patient.getName(), doctor);
        // Act
        final List<Appointment> actual = this.searchAppointments(patient.getName());
        // Assert
        this.assertAppointments(expected, actual, SINGLE_APPOINTMENT, "Doctor should find appointments by patient name");
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByPatientNameAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final Patient patient = this.patients.getLast();
        // get all doctor's appointments with the patient name (not present)
        final List<Appointment> expected = this.appointmentRepository.findAllByPatientNameAndDoctor(patient.getName(), doctor);
        // Act
        final List<Appointment> actual = this.searchAppointments(patient.getName());
        // Assert
        this.assertEmptyAppointments(expected, actual, "Doctor should not find appointments by patient name");
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByPatientSurnameAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final Patient patient = this.patients.getFirst();
        // get all doctor's appointments with the patient surname
        final List<Appointment> expected = this.appointmentRepository
                .findAllByPatientSurnameAndDoctor(patient.getSurname(), doctor);
        // Act
        final List<Appointment> actual = this.searchAppointments(patient.getSurname());
        // Assert
        this.assertAppointments(expected, actual, SINGLE_APPOINTMENT, "Doctor should find appointments by patient surname");
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByPatientSurnameAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final Patient patient = this.patients.getLast();
        // get all doctor's appointments with patient surname (not present)
        final List<Appointment> expected = this.appointmentRepository
                .findAllByPatientSurnameAndDoctor(patient.getSurname(), doctor);
        // Act
        final List<Appointment> actual = this.searchAppointments(patient.getSurname());
        // Assert
        this.assertEmptyAppointments(expected, actual, "Doctor should not find appointments by patient surname");
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByPatientEmailAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final Patient patient = this.patients.getFirst();
        // get all doctor's appointments with patient email
        final List<Appointment> expected = this.appointmentRepository.findAllByPatientEmailAndDoctor(patient.getEmail(), doctor);
        // Act
        final List<Appointment> actual = this.searchAppointments(patient.getEmail());
        // Assert
        this.assertAppointments(expected, actual, SINGLE_APPOINTMENT, "Doctor should find appointments by patient email");
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByPatientEmailAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final Patient patient = this.patients.getLast();
        // get all doctor's appointments with patient email (not present)
        final List<Appointment> expected = this.appointmentRepository.findAllByPatientEmailAndDoctor(patient.getEmail(), doctor);
        // Act
        final List<Appointment> actual = this.searchAppointments(patient.getEmail());
        // Assert
        this.assertEmptyAppointments(expected, actual, "Doctor should not find appointments by patient email");
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByDoctorNameAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        // get all doctor's appointments by doctor name
        final List<Appointment> expected = this.appointmentRepository.findAllByDoctorNameAndDoctor(doctor.getName(), doctor);
        // Act
        final List<Appointment> actual = this.searchAppointments(doctor.getName());
        // Assert
        this.assertAppointments(expected, actual, APPOINTMENTS_PER_DOCTOR, "Doctor should find appointments by doctor name");
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByDoctorNameAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final Doctor anotherDoctor = this.doctors.getLast();
        // get all doctor's appointments by another doctor's name (not present)
        final List<Appointment> expected = this.appointmentRepository.findAllByDoctorNameAndDoctor(anotherDoctor.getName(), doctor);
        // Act
        final List<Appointment> actual = this.searchAppointments(anotherDoctor.getName());
        // Assert
        this.assertEmptyAppointments(expected, actual, "Doctor should not find appointments by doctor name");
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByDoctorSurnameAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        // get all doctor's appointments by doctor surname
        final List<Appointment> expected = this.appointmentRepository.findAllByDoctorSurnameAndDoctor(doctor.getSurname(), doctor);
        // Act
        final List<Appointment> actual = this.searchAppointments(doctor.getSurname());
        // Assert
        this.assertAppointments(expected, actual, APPOINTMENTS_PER_DOCTOR, "Doctor should find appointments by doctor surname");
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByDoctorSurnameAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final Doctor anotherDoctor = this.doctors.getLast();
        // get all doctor's appointments by another doctor's surname (not present)
        final List<Appointment> expected = this.appointmentRepository.findAllByDoctorSurnameAndDoctor(anotherDoctor.getSurname(), doctor);
        // Act
        final List<Appointment> actual = this.searchAppointments(anotherDoctor.getSurname());
        // Assert
        this.assertEmptyAppointments(expected, actual, "Doctor should not find appointments by doctor surname");
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByDoctorEmailAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        // get all doctor's appointments by doctor email
        final List<Appointment> expected = this.appointmentRepository.findAllByDoctorEmailAndDoctor(doctor.getEmail(), doctor);
        // Act
        final List<Appointment> actual = this.searchAppointments(doctor.getEmail());
        // Assert
        this.assertAppointments(expected, actual, APPOINTMENTS_PER_DOCTOR, "Doctor should find appointments by doctor email");
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByDoctorEmailAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final Doctor anotherDoctor = this.doctors.getLast();
        // get all doctor's appointments by another doctor's email (not present)
        final List<Appointment> expected = this.appointmentRepository.findAllByDoctorEmailAndDoctor(anotherDoctor.getEmail(), doctor);
        // Act
        final List<Appointment> actual = this.searchAppointments(anotherDoctor.getEmail());
        // Assert
        this.assertEmptyAppointments(expected, actual, "Doctor should not find appointments by doctor email");
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByPatientFullNameAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final Patient patient = this.patients.getFirst();
        // get all doctor's appointments by the patient's full name
        final List<Appointment> expected = this.appointmentRepository
                .findAllByPatientNameAndPatientSurnameAndDoctor(patient.getName(), patient.getSurname(), doctor);
        // Act
        final List<Appointment> actual = this.searchAppointments(patient.getName() + " " + patient.getSurname());
        // Assert
        this.assertAppointments(expected, actual, SINGLE_APPOINTMENT, "Doctor should find appointments by patient full name");
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByPatientFullNameAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final Patient patient = this.patients.getLast();
        // get all doctor's appointments by the patient's full name (not present)
        final List<Appointment> expected = this.appointmentRepository
                .findAllByPatientNameAndPatientSurnameAndDoctor(patient.getName(), patient.getSurname(), doctor);
        // Act
        final List<Appointment> actual = this.searchAppointments(patient.getName() + " " + patient.getSurname());
        // Assert
        this.assertEmptyAppointments(expected, actual, "Doctor should not find appointments by patient full name");
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByDoctorFullNameAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        // get all doctor's appointments by the doctor's full name
        final List<Appointment> expected = this.appointmentRepository
                .findAllByDoctorNameAndDoctorSurnameAndDoctor(doctor.getName(), doctor.getSurname(), doctor);
        // Act
        final List<Appointment> actual = this.searchAppointments(doctor.getName() + " " + doctor.getSurname());
        // Assert
        this.assertAppointments(expected, actual, APPOINTMENTS_PER_DOCTOR, "Doctor should find appointments by doctor full name");
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByDoctorFullNameAsDoctor() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final Doctor anotherDoctor = this.doctors.getLast();
        // get all doctor's appointments by another doctor's full name (not present)
        final List<Appointment> expected = this.appointmentRepository
                .findAllByDoctorNameAndDoctorSurnameAndDoctor(anotherDoctor.getName(), anotherDoctor.getSurname(), doctor);
        // Act
        final List<Appointment> actual = this.searchAppointments(anotherDoctor.getName() + " " + anotherDoctor.getSurname());
        // Assert
        this.assertEmptyAppointments(expected, actual, "Doctor should not find appointments of another doctor full name");
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByCurrentDateAsDoctor() {
        // Arrange
        final String date = this.testHelper.getCurrentDate();
        final Doctor doctor = this.doctors.getFirst();
        // get all appointments by current date (dd-mm-YYYY) for the doctor
        final List<Appointment> expected = this.appointmentRepository.findByDateAppointmentAndDoctor(date, doctor);
        // Act
        final List<Appointment> actual = this.searchAppointments(date);
        // Assert
        this.assertAppointments(expected, actual, APPOINTMENTS_PER_DOCTOR, "Doctor should find appointments by current date");
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByCurrentYearAsDoctor() {
        // Arrange
        final String year = this.testHelper.getCurrentYear();
        final Doctor doctor = this.doctors.getFirst();
        // get all appointments by current year (YYYY) for the doctor
        final List<Appointment> expected = this.appointmentRepository.findByYearAndDoctor(year, doctor);
        // Act
        final List<Appointment> actual = this.searchAppointments(year);
        // Assert
        this.assertAppointments(expected, actual, APPOINTMENTS_PER_DOCTOR, "Doctor should find appointments by current year");
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByCurrentTimeAsDoctor() {
        // Arrange
        final String time = this.testHelper.getCurrentTime();
        final Doctor doctor = this.doctors.getFirst();
        // get all appointments by current time (hh:mm) for the doctor
        final List<Appointment> expected = this.appointmentRepository.findByTimeAndDoctor(time, doctor);
        // Act
        final List<Appointment> actual = this.searchAppointments(time);
        // Assert
        this.assertAppointments(expected, actual, APPOINTMENTS_PER_DOCTOR, "Doctor should find appointments by current time");
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByLocationAsDoctor() {
        // Arrange
        final String location = this.appointments.getFirst().getLocation();
        final Doctor doctor = this.doctors.getFirst();
        // get all appointments by location for the doctor
        final List<Appointment> expected = this.appointmentRepository.findByLocationAndDoctor(location, doctor);
        // Act
        final List<Appointment> actual = this.searchAppointments(location);
        // Assert
        this.assertAppointments(expected, actual, APPOINTMENT_PER_LOCATION, "Doctor should find appointments by location");
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByLocationAsDoctor() {
        // Arrange
        final String location = this.appointments.getLast().getLocation();
        final Doctor doctor = this.doctors.getFirst();
        // get all appointments by location for the doctor (not present)
        final List<Appointment> expected = this.appointmentRepository.findByLocationAndDoctor(location, doctor);
        // Act
        final List<Appointment> actual = this.searchAppointments(location);
        // Assert
        this.assertEmptyAppointments(expected, actual, "Doctor should not find appointments by location");
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAnAppointmentAsDoctor() {
        // Act
        final List<Appointment> actual = this.searchAppointments("xasd1231231");
        // Assert
        assertTrue(actual.isEmpty(), "The appointments should be empty");
    }

    // -- Patient tests on appointment search --

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAllAppointmentConnectedToPatient() {
        // Arrange
        final Patient patient = this.patients.getFirst();
        // get all the patient's appointments
        final List<Appointment> expected = this.appointmentRepository.getAppointmentByPatient(patient);
        // Act
        final List<Appointment> actual = this.searchAppointments("");
        // Assert
        this.assertAppointments(expected, actual, APPOINTMENTS_FIRST_PATIENT, "Patient should find all connected appointments");
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByPatientNameAsPatient() {
        // arrange
        final Patient patient = this.patients.getFirst();
        // get all patient's appointments by patient name
        final List<Appointment> expected = this.appointmentRepository.findAllByPatientNameAndPatient(patient.getName(), patient);
        // act
        final List<Appointment> actual = this.searchAppointments(patient.getName());
        // assert
        this.assertAppointments(expected, actual, APPOINTMENTS_FIRST_PATIENT, "Patient should find appointments by patient name");
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByPatientNameAsPatient() {
        // arrange
        final Patient patient = this.patients.getFirst();
        final Patient anotherPatient = this.patients.getLast();
        // get all patient's appointments by another patient's name (not present)
        final List<Appointment> expected = this.appointmentRepository.findAllByPatientNameAndPatient(anotherPatient.getName(), patient);
        // act
        final List<Appointment> actual = this.searchAppointments(anotherPatient.getName());
        // assert
        this.assertEmptyAppointments(expected, actual, "Patient should not find appointments by another patient name");
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByPatientSurnameAsPatient() {
        // arrange
        final Patient patient = this.patients.getFirst();
        // get all patient's appointments by patient surname
        final List<Appointment> expected = this.appointmentRepository.findAllByPatientSurnameAndPatient(patient.getSurname(), patient);
        // act
        final List<Appointment> actual = this.searchAppointments(patient.getSurname());
        // assert
        this.assertAppointments(expected, actual, APPOINTMENTS_FIRST_PATIENT, "Patient should find appointments by patient surname");
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByPatientSurnameAsPatient() {
        // arrange
        final Patient patient = this.patients.getFirst();
        final Patient anotherPatient = this.patients.getLast();
        // get all patient's appointments by another patient's surname (not present)
        final List<Appointment> expected = this.appointmentRepository.findAllByPatientSurnameAndPatient(anotherPatient.getSurname(), patient);
        // act
        final List<Appointment> actual = this.searchAppointments(anotherPatient.getSurname());
        // assert
        this.assertEmptyAppointments(expected, actual, "Patient should not find appointments by another patient surname");
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByPatientEmailAsPatient() {
        // arrange
        final Patient patient = this.patients.getFirst();
        // get all patient's appointments by patient email
        final List<Appointment> expected = this.appointmentRepository.findAllByPatientEmailAndPatient(patient.getEmail(), patient);
        // act
        final List<Appointment> actual = this.searchAppointments(patient.getEmail());
        // assert
        this.assertAppointments(expected, actual, APPOINTMENTS_FIRST_PATIENT, "Patient should find appointments by patient email");
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByPatientEmailAsPatient() {
        // arrange
        final Patient patient = this.patients.getFirst();
        final Patient anotherPatient = this.patients.getLast();
        // get all patient's appointments by another patient's email (not present)
        final List<Appointment> expected = this.appointmentRepository.findAllByPatientEmailAndPatient(anotherPatient.getEmail(), patient);
        // act
        final List<Appointment> actual = this.searchAppointments(anotherPatient.getEmail());
        // assert
        this.assertEmptyAppointments(expected, actual, "Patient should not find appointments by another patient email");
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByDoctorNameAsPatient() {
        // arrange
        final Patient patient = this.patients.getFirst();
        final Doctor doctor = this.doctors.getFirst();
        // get all patient's appointments by doctor name
        final List<Appointment> expected = this.appointmentRepository.findAllByDoctorNameAndPatient(doctor.getName(), patient);
        // act
        final List<Appointment> actual = this.searchAppointments(doctor.getName());
        // assert
        this.assertAppointments(expected, actual, SINGLE_APPOINTMENT, "Patient should find appointments by doctor name");
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByDoctorNameAsPatient() {
        // arrange
        final Patient patient = this.patients.getFirst();
        final Doctor doctor = this.doctors.getLast();
        // get all patient's appointments by another doctor's name (not present)
        final List<Appointment> expected = this.appointmentRepository.findAllByDoctorNameAndPatient(doctor.getName(), patient);
        // act
        final List<Appointment> actual = this.searchAppointments(doctor.getName());
        // assert
        this.assertEmptyAppointments(expected, actual, "Patient should not find appointments by another doctor name");
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByDoctorSurnameAsPatient() {
        // arrange
        final Patient patient = this.patients.getFirst();
        final Doctor doctor = this.doctors.getFirst();
        // get all patient's appointments by doctor surname
        final List<Appointment> expected = this.appointmentRepository.findAllByDoctorSurnameAndPatient(doctor.getSurname(), patient);
        // act
        final List<Appointment> actual = this.searchAppointments(doctor.getSurname());
        // assert
        this.assertAppointments(expected, actual, SINGLE_APPOINTMENT, "Patient should find appointments by doctor surname");
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByDoctorSurnameAsPatient() {
        // arrange
        final Patient patient = this.patients.getFirst();
        final Doctor doctor = this.doctors.getLast();
        // get all patient's appointments by another doctor's surname (not present)
        final List<Appointment> expected = this.appointmentRepository.findAllByDoctorSurnameAndPatient(doctor.getSurname(), patient);
        // act
        final List<Appointment> actual = this.searchAppointments(doctor.getSurname());
        this.assertEmptyAppointments(expected, actual, "Patient should not find appointments by another doctor surname");
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByDoctorEmailAsPatient() {
        // arrange
        final Patient patient = this.patients.getFirst();
        final Doctor doctor = this.doctors.getFirst();
        // get all patient's appointments by doctor email
        final List<Appointment> expected = this.appointmentRepository.findAllByDoctorEmailAndPatient(doctor.getEmail(), patient);
        // act
        final List<Appointment> actual = this.searchAppointments(doctor.getEmail());
        // assert
        this.assertAppointments(expected, actual, SINGLE_APPOINTMENT, "Patient should find appointments by doctor email");
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByDoctorEmailAsPatient() {
        // arrange
        final Patient patient = this.patients.getFirst();
        final Doctor doctor = this.doctors.getLast();
        // get all patient's appointments by another doctor's email (not present)
        final List<Appointment> expected = this.appointmentRepository.findAllByDoctorEmailAndPatient(doctor.getEmail(), patient);
        // act
        final List<Appointment> actual = this.searchAppointments(doctor.getEmail());
        // assert
        this.assertEmptyAppointments(expected, actual, "Patient should not find appointments by another doctor email");
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByPatientFullNameAsPatient() {
        // arrange
        final Patient patient = this.patients.getFirst();
        // get all patient's appointments by the patient full name
        final List<Appointment> expected = this.appointmentRepository.findAllByPatientNameAndPatientSurnameAndPatient(patient.getName(), patient.getSurname(), patient);
        // act
        final List<Appointment> actual = this.searchAppointments(patient.getName() + " " + patient.getSurname());
        // assert
        this.assertAppointments(expected, actual, APPOINTMENTS_FIRST_PATIENT, "Patient should find appointments by patient full name");
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByPatientFullNameAsPatient() {
        // arrange
        final Patient patient = this.patients.getFirst();
        final Patient anotherPatient = this.patients.getLast();
        // get all patient's appointments by another patient's full name (not present)
        final List<Appointment> expected = this.appointmentRepository.findAllByPatientNameAndPatientSurnameAndPatient(anotherPatient.getName(), anotherPatient.getSurname(), patient);
        // act
        final List<Appointment> actual = this.searchAppointments(anotherPatient.getName() + " " + anotherPatient.getSurname());
        // assert
        this.assertEmptyAppointments(expected, actual, "Patient should not find appointments by another patient full name");
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByDoctorFullNameAsPatient() {
        // arrange
        final Patient patient = this.patients.getFirst();
        final Doctor doctor = this.doctors.getFirst();
        // get all patient's appointments by the doctor's full name
        final List<Appointment> expected = this.appointmentRepository.findAllByDoctorNameAndDoctorSurnameAndPatient(doctor.getName(), doctor.getSurname(), patient);
        // act
        final List<Appointment> actual = this.searchAppointments(doctor.getName() + " " + doctor.getSurname());
        // assert
        this.assertAppointments(expected, actual, SINGLE_APPOINTMENT, "Patient should find appointments by doctor full name");
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByDoctorFullNameAsPatient() {
        // arrange
        final Patient patient = this.patients.getFirst();
        final Doctor doctor = this.doctors.getLast();
        // get all patient's appointments by another doctor's full name (not present)
        final List<Appointment> expected = this.appointmentRepository.findAllByDoctorNameAndDoctorSurnameAndPatient(doctor.getName(), doctor.getSurname(), patient);
        // act
        final List<Appointment> actual = this.searchAppointments(doctor.getName() + " " + doctor.getSurname());
        // assert
        this.assertEmptyAppointments(expected, actual, "Patient should not find appointments by another doctor full name");
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByCurrentDateAsPatient() {
        // arrange
        final String date = this.testHelper.getCurrentDate();
        final Patient patient = this.patients.getFirst();
        // get all appointments by the current date (dd-mm-YYYY) for the patient
        final List<Appointment> expected = this.appointmentRepository.findByDateAppointmentAndPatient(date, patient);
        // act
        final List<Appointment> actual = this.searchAppointments(date);
        // assert
        this.assertAppointments(expected, actual, APPOINTMENTS_FIRST_PATIENT, "Patient should find appointments by current date");
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByCurrentYearAsPatient() {
        // arrange
        final String year = this.testHelper.getCurrentYear();
        final Patient patient = this.patients.getFirst();
        // get all appointments by the current year (YYYY) for the patient
        final List<Appointment> expected = this.appointmentRepository.findByYearAndPatient(year, patient);
        // act
        final List<Appointment> actual = this.searchAppointments(year);
        // assert
        this.assertAppointments(expected, actual, APPOINTMENTS_FIRST_PATIENT, "Patient should find appointments by current year");
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByCurrentTimeAsPatient() {
        // arrange
        final String time = this.testHelper.getCurrentTime();
        final Patient patient = this.patients.getFirst();
        // get all appointments by current time (hh:mm) for the patient
        final List<Appointment> expected = this.appointmentRepository.findByTimeAndPatient(time, patient);
        // act
        final List<Appointment> actual = this.searchAppointments(time);
        // assert
        this.assertAppointments(expected, actual, APPOINTMENTS_FIRST_PATIENT, "Patient should find appointments by current time");
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldFindAppointmentsByLocationAsPatient() {
        // arrange
        final String location = this.appointments.getFirst().getLocation();
        final Patient patient = this.patients.getFirst();
        // get all appointments by location for the patient
        final List<Appointment> expected = this.appointmentRepository.findByLocationAndPatient(location, patient);
        // act
        final List<Appointment> actual = this.searchAppointments(location);
        // assert
        this.assertAppointments(expected, actual, SINGLE_APPOINTMENT, "Patient should find appointments by location");
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAppointmentsByLocationAsPatient() {
        // arrange
        final String location = this.appointments.getLast().getLocation();
        final Patient patient = this.patients.getFirst();
        // get all appointments by location for the patient (not present)
        final List<Appointment> expected = this.appointmentRepository.findByLocationAndPatient(location, patient);
        // act
        final List<Appointment> actual = this.searchAppointments(location);
        // assert
        this.assertEmptyAppointments(expected, actual, "Patient should not find appointments by location");
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotFindAnAppointmentAsPatient() {
        // Act
        final List<Appointment> actual = this.searchAppointments("qqwe123123");
        // Assert
        assertTrue(actual.isEmpty(), "The appointments should be empty");
    }

    @Test
    void shouldThrowConstraintViolationIfSearchAppointmentsWhenUserNotLoggedIn() {
        // Arrange
        SecurityContextHolder.clearContext();
        // Act
        final Executable action = () -> this.appointmentService.searchAppointments(
                "",
                null,
                null,
                null
        );
        // Assert
        assertThrows(ConstraintViolationException.class, action);
    }

    // -- Tests for getting appointment by ID --

    @Test
    void shouldThrowConstraintViolationIfUserNotLoggedInWhenGettingAppointmentById() {
        // Arrange
        SecurityContextHolder.clearContext();

        // Act
        final Executable action = () -> this.appointmentService.getAppointmentById(
                1,
                null,
                null,
                null
        );

        // Assert
        assertThrows(ConstraintViolationException.class, action);
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldThrowNotFoundExceptionWhenAppointmentIdIsZero() {
        // Act
        final Executable action = () -> this.getAppointmentById(0);

        // Assert
        assertThrows(NotFoundException.class, action);
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldBeAbleToFetchAllAppointmentsAsAdmin() {
        // Act & Assert
        assertAll(
                this.appointments.stream().map(app -> () -> assertAppointmentFound(app.getId()))
        );
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldAllowDoctorToFetchOwnAppointments() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final List<Appointment> doctorAppointments = this.appointments.stream()
                .filter(app -> app.getDoctor().getId().equals(doctor.getId()))
                .toList();

        // Act & Assert
        assertAccessToAppointments(doctorAppointments, id -> () -> assertAppointmentFound(id));
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldDenyDoctorAccessToOthersAppointments() {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final List<Appointment> otherAppointments = this.appointments.stream()
                .filter(app -> !app.getDoctor().getId().equals(doctor.getId()))
                .toList();

        // Act & Assert
        assertAccessToAppointments(otherAppointments, id -> () -> assertAppointmentNotFound(id));
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldAllowPatientToFetchOwnAppointments() {
        // Arrange
        final Patient patient = this.patients.getFirst();
        final List<Appointment> patientAppointments = this.appointments.stream()
                .filter(app -> app.getPatient().getId().equals(patient.getId()))
                .toList();

        // Act & Assert
        assertAccessToAppointments(patientAppointments, id -> () -> assertAppointmentFound(id));
    }


    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldDenyPatientAccessToOthersAppointments() {
        // Arrange
        final Patient patient = this.patients.getFirst();
        final List<Appointment> otherAppointments = this.appointments.stream()
                .filter(app -> !app.getPatient().getId().equals(patient.getId()))
                .toList();

        // Act & Assert
        assertAccessToAppointments(otherAppointments, id -> () -> assertAppointmentNotFound(id));
    }
}