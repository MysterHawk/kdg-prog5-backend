package be.kdg.prog5.hcs.webapi;

import be.kdg.prog5.hcs.TestHelper;
import be.kdg.prog5.hcs.constants.ApiEndpoints;
import be.kdg.prog5.hcs.domain.Appointment;
import be.kdg.prog5.hcs.domain.Doctor;
import be.kdg.prog5.hcs.domain.Patient;
import be.kdg.prog5.hcs.domain.enums.UserRole;
import be.kdg.prog5.hcs.helpers.DtoHelper;
import be.kdg.prog5.hcs.helpers.SecurityHelper;
import be.kdg.prog5.hcs.repository.AppointmentRepository;
import be.kdg.prog5.hcs.security.CustomUser;
import be.kdg.prog5.hcs.webapi.dto.AppointmentDto;
import be.kdg.prog5.hcs.webapi.dto.PatchAppointmentDto;
import be.kdg.prog5.hcs.webapi.dto.mapper.AppointmentMapper;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.TestExecutionEvent;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import static be.kdg.prog5.hcs.constants.AppointmentTestConstants.*;
import static be.kdg.prog5.hcs.constants.TestUsers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Unit tests for the Appointment API controller.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@SuppressWarnings({"PMD.ExcessiveImports", "PMD.TooManyMethods", "PMD.TooManyStaticImports"})
class AppointmentApiControllerTest {
    /**
     * MockMvc instance for testing the API endpoints
     */
    @Autowired
    private MockMvc mockMvc;
    /**
     * Repository for managing appointment data persistence
     */
    @Autowired
    private AppointmentRepository appRepo;
    /**
     * Mapper for converting Appointment entities to DTOs
     */
    @Autowired
    private AppointmentMapper appMapper;
    /**
     * Helper class for test setup and utilities
     */
    @Autowired
    private TestHelper testHelper;

    /**
     * Helper class for converting JSON to DTOs and vice versa
     */
    @Autowired
    private DtoHelper dtoHelper;

    /**
     * Helper class for managing security-related operations
     */
    @Autowired
    private SecurityHelper securityHelper;

    /**
     * List of appointments created for testing
     */
    private List<Appointment> appointments;
    /**
     * List of doctors created for testing
     */
    private List<Doctor> doctors;
    /**
     * List of patients created for testing
     */
    private List<Patient> patients;

    /**
     * Default constructor for AppointmentApiControllerTest.
     */
    public AppointmentApiControllerTest() {
        // Default constructor
        appointments = new ArrayList<>();
        doctors = new ArrayList<>();
        patients = new ArrayList<>();
    }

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

    // Helper methods

    @SuppressWarnings("PMD.SignatureDeclareThrowsException")
    private void assertAppointments(final List<Appointment> expectedApp,
                                    final Integer size,
                                    final String searchTerm) throws Exception {
        // Arrange

        // Convert expected appointments to DTOs for comparison
        final List<AppointmentDto> expectedAppsDto = expectedApp.stream()
                .map(this.appMapper::toAppointmentDto)
                .toList();

        // Act & Assert
        this.mockMvc.perform(
                get(ApiEndpoints.API_SEARCH_APPOINTMENTS, searchTerm)
        ).andExpectAll(
                status().isOk(),
                content().contentType(MediaType.APPLICATION_JSON),
                jsonPath("$.length()").value(size),
                result -> {
                    // Extract the JSON response as string
                    final String jsonResponse = result.getResponse().getContentAsString();
                    // Convert JSON to List of AppointmentDto objects
                    final List<AppointmentDto> actualAppsDto = this.dtoHelper.convertJsonToAppointmentDto(jsonResponse);

                    // Assert - compare DTOs directly
                    assertAll("Complete validation for search term: " + searchTerm,
                            // Input validation assertions
                            () -> assertNotNull(expectedApp, "Expected appointments list should not be null"),
                            () -> assertEquals(size, expectedApp.size(), "Expected number of appointments does not match the actual number"),
                            // Comparison assertions
                            () -> assertEquals(size, actualAppsDto.size(),
                                    "The expected number of appointments is not the same as the actual number of appointments returned"),
                            () -> assertEquals(new HashSet<>(expectedAppsDto), new HashSet<>(actualAppsDto),
                                    "The expected and actual appointments are not equal")
                    );
                }
        );
    }

    @Test
    @Transactional
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void adminRetrievesAllAppointmentsAndShouldGetSixAppointments() throws Exception {
        // Arrange
        final List<Appointment> apps = this.appRepo.findAll();

        // Act and Assert
        this.assertAppointments(apps, TOTAL_APPOINTMENTS, "");
    }

    @Test
    @Transactional
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void doctorRetrievesAllAppointmentsAndShouldGetTwoAppointments() throws Exception {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        // get expected appointments
        final List<Appointment> apps = this.appRepo.findAllAppointmentsByDoctor(doctor);

        // Act and Assert
        this.assertAppointments(apps, APPOINTMENTS_PER_DOCTOR, "");
    }

    @Test
    @Transactional
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void patientRetrievesAllAppointmentsAndShouldGetThreeAppointments() throws Exception {
        // Arrange
        final Patient patient = this.patients.getFirst();
        // get expected appointments
        final List<Appointment> apps = this.appRepo.findAllAppointmentsByPatient(patient);

        // Act and Assert
        this.assertAppointments(apps, APPOINTMENTS_FIRST_PATIENT, "");
    }

    @Test
    @Transactional
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void searchAppointmentsForAdminShouldReturnTwoAppointments() throws Exception {
        // Arrange
        final Doctor doctor = this.doctors.get(1);
        // get expected appointments
        final List<Appointment> apps = this.appRepo.findAllByDoctorName(doctor.getName());

        // Act and Assert
        this.assertAppointments(apps, APPOINTMENTS_SECOND_PATIENT, doctor.getName());
    }

    @Test
    @Transactional
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void searchAppointmentsForDoctorShouldReturnOneAppointment() throws Exception {
        // Arrange
        final Doctor doctor = this.doctors.getFirst();
        final Patient patient = this.patients.getFirst();

        // get expected appointments
        final List<Appointment> apps = this.appRepo
                .findAllByPatientEmailAndDoctor(patient.getEmail(), doctor);

        // Act and Assert
        this.assertAppointments(apps, SINGLE_APPOINTMENT, patient.getEmail());
    }

    @Test
    @Transactional
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void searchAppointmentsForPatientShouldReturnOneAppointment() throws Exception {
        // Arrange
        final Patient patient = this.patients.getFirst();
        final Doctor doctor = this.doctors.get(1);

        // get expected appointments
        final List<Appointment> apps = this.appRepo
                .findAllByDoctorNameAndPatient(doctor.getName(), patient);

        // Act and Assert
        this.assertAppointments(apps, SINGLE_APPOINTMENT, doctor.getName());
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void searchAppointmentsForAdminShouldReturnNoAppointments() throws Exception {
        // Arrange
        final String searchTerm = "nonexistent_doctor";

        // Act & Assert
        this.mockMvc.perform(
                get(ApiEndpoints.API_SEARCH_APPOINTMENTS, searchTerm)
        ).andExpect(status().isNoContent());
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void searchAppointmentsForDoctorShouldReturnNoAppointments() throws Exception {
        // Arrange
        final String searchTerm = "nonexistent.patient@example.com";

        // Act & Assert
        this.mockMvc.perform(
                get(ApiEndpoints.API_SEARCH_APPOINTMENTS, searchTerm)
        ).andExpect(status().isNoContent());
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void searchAppointmentsForPatientShouldReturnNoAppointments() throws Exception {
        // Arrange
        final String searchTerm = "Dr. Nonexistent";

        // Act & Assert
        this.mockMvc.perform(
                get(ApiEndpoints.API_SEARCH_APPOINTMENTS, searchTerm)
        ).andExpect(status().isNoContent());
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void deleteAppointmentAsAdminShouldSucceed() throws Exception {
        // Arrange
        final Appointment appToDelete = this.appointments.getFirst();
        final Integer appointmentId = appToDelete.getId();

        // Act & Assert
        this.mockMvc.perform(delete(ApiEndpoints.API_APPOINTMENT_BY_ID, appointmentId).with(csrf()))
                .andExpectAll(
                        status().isNoContent(),
                        result -> {
                            // Verify the appointment was deleted
                            assertFalse(this.appRepo.existsById(appointmentId), "Appointment was not deleted");
                        }
                );
    }

    @Test
    @SuppressWarnings("PMD.AvoidInstantiatingObjectsInLoops")
    void deleteAppointmentAsAnyDoctorForOwnAppointmentShouldSucceed() throws Exception {
        // Arrange
        for (final Doctor doctor : this.doctors) {
            // skip the last doctor, it has no appointments
            if (doctor.equals(this.doctors.getLast())) {
                continue;
            }

            // get the logged-in user doctor
            final CustomUser userDoctor = this.securityHelper.getLoggedInUser(doctor.getEmail(), UserRole.DOCTOR);

            // Find an appointment that belongs to this doctor
            final Appointment appToDelete = this.appointments.stream()
                    .filter(appointment -> appointment.getDoctor().getId().equals(doctor.getId()))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("No appointment found for doctor"));

            final Integer appointmentId = appToDelete.getId();

            // Act & Assert
            this.mockMvc.perform(delete(ApiEndpoints.API_APPOINTMENT_BY_ID, appointmentId)
                            .with(csrf())
                            .with(user(userDoctor)))
                    .andExpectAll(
                            status().isNoContent(),
                            result -> {
                                // Verify the appointment was deleted
                                assertFalse(this.appRepo.existsById(appointmentId), "Appointment was not deleted");
                            }
                    );
        }
    }

    @Test
    @SuppressWarnings("PMD.AvoidInstantiatingObjectsInLoops")
    void deleteAppointmentAsAnyDoctorForOtherDoctorAppointmentShouldReturnForbidden() throws Exception {
        // Arrange
        for (final Doctor doctor : this.doctors) {
            // skip the last doctor, it has no appointments
            if (doctor.equals(this.doctors.getLast())) {
                continue;
            }

            // get the logged-in user doctor
            final CustomUser userDoctor = this.securityHelper.getLoggedInUser(doctor.getEmail(), UserRole.DOCTOR);

            // Find an appointment that belongs to a different doctor
            final Appointment appOtherDoctor = this.appointments.stream()
                    .filter(appointment -> !appointment.getDoctor().getId().equals(doctor.getId()))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("No appointment found for other doctor"));

            final Integer appointmentId = appOtherDoctor.getId();

            // Act & Assert
            this.mockMvc.perform(delete(ApiEndpoints.API_APPOINTMENT_BY_ID, appointmentId)
                    .with(csrf())
                    .with(user(userDoctor))
            ).andExpectAll(
                    status().isForbidden(),
                    result -> {
                        // Verify the appointment was not deleted
                        assertTrue(this.appRepo.existsById(appointmentId), "Appointment was deleted");
                    }
            );
        }
    }

    @Test
    void deleteAppointmentAsAnyPatientShouldReturnForbidden() throws Exception {
        // Arrange
        for (final Patient patient : this.patients) {
            // get the logged-in user patient
            final CustomUser userPatient = this.securityHelper.getLoggedInUser(patient.getEmail(), UserRole.PATIENT);
            for (final Appointment appointment : this.appointments) {
                // Act & Assert
                this.mockMvc.perform(delete(ApiEndpoints.API_APPOINTMENT_BY_ID, appointment.getId())
                        .with(csrf())
                        .with(user(userPatient))
                ).andExpectAll(
                        status().isForbidden(),
                        result -> {
                            // Verify the appointment was not deleted
                            assertTrue(this.appRepo.existsById(appointment.getId()), "Appointment was deleted");
                        }
                );
            }
        }
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void deleteNonExistentAppointmentAsAdminShouldReturnNotFound() throws Exception {
        // Act & Assert
        this.mockMvc.perform(delete(ApiEndpoints.API_APPOINTMENT_BY_ID, 99_999).with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void deleteNonExistentAppointmentAsDoctorShouldReturnNotFound() throws Exception {
        // Act & Assert
        this.mockMvc.perform(delete(ApiEndpoints.API_APPOINTMENT_BY_ID, 99_999).with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void updateAppointmentAsAdminShouldReturnNoContent() throws Exception {
        // Arrange
        final Appointment appToUpdate = this.appointments.getFirst();
        final Doctor newDoctor = this.doctors.get(1); // Different doctor
        final Patient newPatient = this.patients.get(1); // Different patient
        final String newLocation = "Updated Room 301";
        final LocalDateTime newDateTime = LocalDateTime.now().plusDays(1).withHour(14).withMinute(30).withNano(0);

        final PatchAppointmentDto patchDto = this.dtoHelper.createPatchAppointmentDto(
                newDoctor.getId(),
                newPatient.getId(),
                newDateTime,
                newLocation
        );

        // Act & Assert
        this.mockMvc.perform(patch(ApiEndpoints.API_APPOINTMENT_BY_ID, appToUpdate.getId()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(this.dtoHelper.asJsonString(patchDto)))
                .andExpectAll(
                        status().isNoContent(),
                        result -> {
                            // Verify the appointment was updated
                            final Appointment updatedApp = this.appRepo.findById(appToUpdate.getId()).orElseThrow();
                            assertAll("Verify updated appointment",
                                    () -> assertEquals(newLocation, updatedApp.getLocation(), "Location was not updated"),
                                    () -> assertEquals(newDateTime, updatedApp.getDateAppointment(), "Date and time were not updated")
                            );
                        }
                );
    }

    @Test
    @Transactional
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void updateAppointmentWithPartialDataShouldUpdateOnlyProvidedFields() throws Exception {
        // Arrange
        final Appointment appToUpdate = this.appointments.getFirst();
        final String originalLocation = appToUpdate.getLocation();
        final LocalDateTime originalDateTime = appToUpdate.getDateAppointment();
        final String newLocation = "Partially Updated Room";

        // Create a patch DTO with only the location field updated
        final PatchAppointmentDto patchDto = new PatchAppointmentDto();
        // Set only the location field
        patchDto.setLocation(newLocation);

        // Act & Assert
        this.mockMvc.perform(patch(ApiEndpoints.API_APPOINTMENT_BY_ID, appToUpdate.getId()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(this.dtoHelper.asJsonString(patchDto)))
                .andExpectAll(
                        status().isNoContent(),
                        result -> {
                            // Verify only the intended field was updated
                            final Appointment updatedApp = this.appRepo.findById(appToUpdate.getId()).orElseThrow();
                            assertAll("Verify partial update",
                                    () -> assertEquals(originalDateTime, updatedApp.getDateAppointment(), "Date was not updated"),
                                    () -> assertNotEquals(originalLocation, updatedApp.getLocation(), "Location was not updated")
                            );
                        }
                );
    }

    @Test
    void updateOwnAppointmentAsAnyDoctorShouldReturnNoContent() throws Exception {
        // Arrange
        for (final Doctor doctor : this.doctors) {
            final CustomUser userDoctor = this.securityHelper.getLoggedInUser(doctor.getEmail(), UserRole.DOCTOR);

            // Skip the 4th doctor who has no appointments by design
            if (doctor.equals(this.doctors.getLast())) {
                continue;
            }

            // Find an appointment belonging to this doctor
            final Appointment appToUpdate = this.appointments.stream()
                    .filter(a -> a.getDoctor().getId().equals(doctor.getId()))
                    .findFirst()
                    .orElseThrow();

            final String newLocation = "Updated Room 401";
            final PatchAppointmentDto patchDto = this.dtoHelper.createPatchAppointmentDto(
                    null,
                    this.patients.getLast().getId(),
                    null,
                    newLocation
            );

            // Act & Assert
            this.mockMvc.perform(patch(ApiEndpoints.API_APPOINTMENT_BY_ID, appToUpdate.getId())
                            .with(csrf()).with(user(userDoctor))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(this.dtoHelper.asJsonString(patchDto)))
                    .andExpectAll(status().isNoContent(),
                            result -> {
                                // Verify the appointment was updated
                                final Appointment updatedApp = this.appRepo.findById(appToUpdate.getId()).orElseThrow();
                                assertEquals(newLocation, updatedApp.getLocation(), "Location was not updated");
                            }
                    );
        }
    }

    @Test
    void updateOtherDoctorAppointmentAsAnyDoctorShouldReturnForbidden() throws Exception {
        // Arrange
        for (final Doctor doctor : this.doctors) {
            final CustomUser userDoctor = this.securityHelper.getLoggedInUser(doctor.getEmail(), UserRole.DOCTOR);

            // Skip the 4th doctor who has no appointments by design
            if (doctor.equals(this.doctors.getLast())) {
                continue;
            }

            // Find an appointment NOT belonging to this doctor
            final Appointment appToUpdate = this.appointments.stream()
                    .filter(a -> !a.getDoctor().getId().equals(doctor.getId()))
                    .findFirst()
                    .orElseThrow();

            final PatchAppointmentDto patchDto = this.dtoHelper.createPatchAppointmentDto(
                    null,
                    this.patients.getFirst().getId(),
                    null,
                    "Should not update"
            );

            // Act & Assert
            this.mockMvc.perform(patch(ApiEndpoints.API_APPOINTMENT_BY_ID, appToUpdate.getId())
                            .with(csrf()).with(user(userDoctor))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(this.dtoHelper.asJsonString(patchDto)))
                    .andExpect(status().isForbidden());
        }
    }

    @Test
    void updateAnyAppointmentAsAnyPatientShouldReturnForbidden() throws Exception {
        // Arrange
        for (final Patient patient : this.patients) {
            final CustomUser userPatient = this.securityHelper.getLoggedInUser(patient.getEmail(), UserRole.PATIENT);

            for (final Appointment appToUpdate : this.appointments) {
                final PatchAppointmentDto patchDto = this.dtoHelper.createPatchAppointmentDto(
                        appToUpdate.getDoctor().getId(),
                        appToUpdate.getPatient().getId(),
                        appToUpdate.getDateAppointment(),
                        "Patient attempt"
                );

                // Act & Assert
                this.mockMvc.perform(patch(ApiEndpoints.API_APPOINTMENT_BY_ID, appToUpdate.getId())
                                .with(csrf()).with(user(userPatient))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(this.dtoHelper.asJsonString(patchDto)))
                        .andExpect(status().isForbidden());
            }
        }
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void updateNonExistentAppointmentShouldReturnNotFound() throws Exception {
        // Arrange
        final Integer nonExistentId = 999_999;
        final PatchAppointmentDto patchDto = this.dtoHelper.createPatchAppointmentDto(
                null,
                null,
                LocalDateTime.now(),
                "Non-existent appointment"
        );

        // Act & Assert
        this.mockMvc.perform(patch(ApiEndpoints.API_APPOINTMENT_BY_ID, nonExistentId).with(csrf()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(this.dtoHelper.asJsonString(patchDto)))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateAppointmentWithoutAuthenticationShouldReturnForbidden() throws Exception {
        // Arrange
        final Appointment appToUpdate = this.appointments.getFirst();
        final PatchAppointmentDto patchDto = this.dtoHelper.createPatchAppointmentDto(
                null,
                null,
                null,
                "Unauthorized attempt"
        );

        // Act & Assert - No authentication context
        this.mockMvc.perform(patch(ApiEndpoints.API_SEARCH_APPOINTMENTS, appToUpdate.getId()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(this.dtoHelper.asJsonString(patchDto)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void updateAppointmentWithMalformedJsonShouldReturnBadRequest() throws Exception {
        // Arrange
        final Appointment appToUpdate = this.appointments.getFirst();
        final String malformedJson = "{ \"doctorId\": invalid_json }";

        // Act & Assert
        this.mockMvc.perform(patch(ApiEndpoints.API_APPOINTMENT_BY_ID, appToUpdate.getId()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(malformedJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldThrowValidationExceptionForInvalidAppointmentDataDuringUpdate() throws Exception {
        // Arrange
        final Appointment appointment = this.appointments.getFirst();

        final PatchAppointmentDto invalidDto = new PatchAppointmentDto(
                -1,                  // doctorId, if present, must be greater than 0, not negative
                -1,                          // patientId, if present, must be greater than 0, not negative
                "2",                         // datetime, if present, must be in format yyyy-MM-dd HH:mm:ss
                ""                           // location, if present, must not be blank
        );

        // Act & Assert
        this.mockMvc.perform(patch(ApiEndpoints.API_APPOINTMENT_BY_ID, appointment.getId())
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(this.dtoHelper.asJsonString(invalidDto)))
                .andExpectAll(
                        status().isBadRequest(),
                        jsonPath("$.errors.dateAppointment").value("Birth date must be in format yyyy-MM-dd HH:mm:ss"),
                        jsonPath("$.errors.doctorId").value("doctorId must be greater than 0"),
                        jsonPath("$.errors.patientId").value("patientId must be greater than 0"),
                        jsonPath("$.errors.location").value("Gender must not be blank")
                );

    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldThrowExceptionForNullOrEmptyRequestBodyInUpdateAppointment() throws Exception {
        // arrange
        final Appointment appointment = this.appointments.getFirst();
        // act and assert
        this.mockMvc.perform(patch(ApiEndpoints.API_APPOINTMENT_BY_ID, appointment.getId()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    @Transactional
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldThrowConflictErrorIfAppointmentAlreadyExistsDuringUpdate() throws Exception {
        // arrange
        for (final Patient patient : this.patients) {
            // skip the last patient, it has only one appointment
            if (patient.equals(this.patients.getLast())) {
                continue;
            }

            // get all appointments for the current patient
            final List<Appointment> userAppointments = this.appointments
                    .stream()
                    .filter(appointment -> appointment.getPatient().getId().equals(patient.getId())).toList();

            // get the first and last appointments for the patient
            final Appointment appToUpdate = userAppointments.getFirst();
            final Appointment conflictApp = userAppointments.getLast();


            final PatchAppointmentDto patchDto = this.dtoHelper.createPatchAppointmentDto(
                    conflictApp.getDoctor().getId(),
                    conflictApp.getPatient().getId(),
                    conflictApp.getDateAppointment(),
                    conflictApp.getLocation()
            );

            // act
            this.mockMvc.perform(patch(ApiEndpoints.API_APPOINTMENT_BY_ID, appToUpdate.getId()).with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(this.dtoHelper.asJsonString(patchDto)))
                    .andExpectAll(
                            status().isConflict(),
                            result -> {
                                // assert that the appointment has not been updated
                                final Appointment updatedApp = this.appRepo.findById(appToUpdate.getId()).orElseThrow();
                                assertEquals(appToUpdate, updatedApp, "Appointment was updated when it should not have been");
                            }
                    );
        }
    }
}