package be.kdg.prog5.hcs.webapi;

import be.kdg.prog5.hcs.TestHelper;
import be.kdg.prog5.hcs.constants.ApiEndpoints;
import be.kdg.prog5.hcs.domain.Appointment;
import be.kdg.prog5.hcs.domain.Doctor;
import be.kdg.prog5.hcs.domain.Patient;
import be.kdg.prog5.hcs.domain.Prescription;
import be.kdg.prog5.hcs.domain.enums.UserRole;
import be.kdg.prog5.hcs.helpers.DtoHelper;
import be.kdg.prog5.hcs.helpers.SecurityHelper;
import be.kdg.prog5.hcs.repository.PrescriptionRepository;
import be.kdg.prog5.hcs.security.CustomUser;
import be.kdg.prog5.hcs.webapi.dto.PrescriptionDto;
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
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.util.ArrayList;
import java.util.List;

import static be.kdg.prog5.hcs.constants.TestUsers.ADMIN_USER;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Unit tests for the Prescription API controller.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@SuppressWarnings({"PMD.TooManyMethods", "PMD.TooManyStaticImports", "PMD.ExcessiveImports", "PMD.AvoidInstantiatingObjectsInLoops"})
class PrescriptionApiControllerTest {
    /**
     * MockMvc instance for testing the API endpoints
     */
    @Autowired
    private MockMvc mockMvc;
    /**
     * Repository for managing prescription data persistence
     */
    @Autowired
    private PrescriptionRepository presRepo;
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
     * Constructor for PrescriptionApiControllerTest
     */
    public PrescriptionApiControllerTest() {
        // Default constructor for JUnit
        patients = new ArrayList<>();
        doctors = new ArrayList<>();
        appointments = new ArrayList<>();
    }

    @BeforeEach
    void setUp() {
        this.patients = this.testHelper.createPatients();
        this.doctors = this.testHelper.createDoctors();
        this.testHelper.createUserAdmin();
        this.appointments = this.testHelper.createAppointmentsWithPrescriptions(this.doctors, this.patients);

    }

    @AfterEach
    void tearDown() {
        this.testHelper.cleanUp();
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldBeAbleToUpdatePrescriptionAsAdmin() throws Exception {
        // arrange
        final Appointment appointment = this.appointments.getFirst();
        final Prescription prescription = appointment.getPrescriptions().getFirst();
        final PrescriptionDto updateDto = new PrescriptionDto(
                prescription.getId(),
                "Updated Medication",
                5,
                "Updated description",
                "REFILL",
                appointment.getId()
        );

        // act
        this.mockMvc.perform(
                        MockMvcRequestBuilders
                                .put(ApiEndpoints.API_PRESCRIPTION_BY_ID, prescription.getId()).with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(this.dtoHelper.asJsonString(updateDto)))
                .andExpectAll(
                        status().isNoContent(),
                        result -> {
                            final Prescription updatedPres = this.presRepo.findById(prescription.getId()).orElseThrow();
                            assertEquals(updateDto.getName(), updatedPres.getName(), "Prescription name should be updated");
                            assertEquals(updateDto.getQuantity(), updatedPres.getQuantity(), "Prescription quantity should be updated");
                            assertEquals(updateDto.getDescription(), updatedPres.getDescription(), "Prescription description should be updated");
                        }
                );
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldThrowAConflictExceptionWhenTheSamePrescriptionAlreadyExistsForAppointmentDuringUpdate() throws Exception {
        // arrange
        final Appointment appointment = this.appointments.getFirst();
        final List<Prescription> prescriptions = new ArrayList<>(appointment.getPrescriptions());

        final Prescription prescription1 = prescriptions.getFirst();
        final Prescription prescription2 = prescriptions.getLast();

        final PrescriptionDto updateDto = new PrescriptionDto(
                prescription1.getId(),
                prescription2.getName(),
                prescription2.getQuantity(),
                prescription2.getDescription(),
                prescription2.getPrescriptionType().toString(),
                appointment.getId()
        );

        // act and assert
        this.mockMvc.perform(
                        MockMvcRequestBuilders
                                .put(ApiEndpoints.API_PRESCRIPTION_BY_ID, prescription1.getId()).with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(this.dtoHelper.asJsonString(updateDto)))
                .andExpectAll(
                        status().isConflict(),
                        result -> {
                            final Prescription updatedPres = this.presRepo.findById(prescription1.getId()).orElseThrow();
                            assertAll(
                                    () -> assertEquals(prescription1.getName(), updatedPres.getName(), "Prescription name should not be changed"),
                                    () -> assertEquals(prescription1.getQuantity(), updatedPres.getQuantity(), "Prescription quantity should not be changed"),
                                    () -> assertEquals(prescription1.getDescription(), updatedPres.getDescription(), "Prescription description should not be changed"),
                                    () -> assertEquals(prescription1.getPrescriptionType(), updatedPres.getPrescriptionType(), "Prescription type should not be changed")
                            );
                        }
                );
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldThrowNotFoundExceptionWhenPrescriptionDoesNotExist() throws Exception {
        // arrange
        final Appointment appointment = this.appointments.getFirst();
        final PrescriptionDto updateDto = new PrescriptionDto(
                99_999,
                "Test Medication",
                1,
                "Test description",
                "LAB_TEST",
                appointment.getId()
        );

        // act and assert
        this.mockMvc.perform(
                        MockMvcRequestBuilders
                                .put(ApiEndpoints.API_PRESCRIPTION_BY_ID, 99_999).with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(this.dtoHelper.asJsonString(updateDto)))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldThrowValidationExceptionForInvalidPrescriptionDataDuringUpdate() throws Exception {
        // arrange
        final Appointment appointment = this.appointments.getFirst();
        final Prescription prescription = appointment.getPrescriptions().getFirst();

        final PrescriptionDto invalidDto = new PrescriptionDto(
                prescription.getId(),
                "",        // name - blank
                -1,        // quantity - negative
                "",        // description - blank
                "INVALID", // invalid prescription type
                null       // appointmentId - null
        );

        // act and assert
        this.mockMvc.perform(
                        MockMvcRequestBuilders
                                .put(ApiEndpoints.API_PRESCRIPTION_BY_ID, prescription.getId()).with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(this.dtoHelper.asJsonString(invalidDto)))
                .andExpectAll(
                        status().isBadRequest(),
                        jsonPath("$.errors.name").value("Name cannot be blank"),
                        jsonPath("$.errors.quantity").value("Quantity must be greater than 0"),
                        jsonPath("$.errors.description").value("Description cannot be blank"),
                        jsonPath("$.errors.prescriptionType").value("Prescription type must be one of: MEDICATION, THERAPY, DIET, LAB_TEST, REFILL, MEDICAL_LEAVE, OTHER"),
                        jsonPath("$.errors.appointmentId").value("Appointment ID cannot be null")
                );
    }

    @Test
    void shouldThrowAForbiddenExceptionIfNotLoggedInForUpdate() throws Exception {
        // arrange
        final Appointment appointment = this.appointments.getFirst();
        final Prescription prescription = appointment.getPrescriptions().getFirst();
        final PrescriptionDto updateDto = new PrescriptionDto(
                prescription.getId(),
                "Test Update",
                1,
                "Test description",
                "MEDICATION",
                appointment.getId()
        );

        // act and assert
        this.mockMvc.perform(
                        MockMvcRequestBuilders
                                .put(ApiEndpoints.API_PRESCRIPTION_BY_ID, prescription.getId()).with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(this.dtoHelper.asJsonString(updateDto)))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldBeAbleToUpdatePrescriptionIfIOwnAppointmentAsDoctor() throws Exception {
        for (final Doctor doctor : this.doctors) {
            final CustomUser userDoctor = this.securityHelper.getLoggedInUser(doctor.getEmail(), UserRole.DOCTOR);

            // Find appointments owned by this doctor
            final List<Appointment> doctorApps = this.appointments.stream()
                    .filter(appointment -> appointment.getDoctor().getId().equals(doctor.getId()))
                    .toList();

            for (final Appointment app : doctorApps) {
                if (!app.getPrescriptions().isEmpty()) {
                    final Prescription prescription = app.getPrescriptions().getFirst();
                    final PrescriptionDto updateDto = new PrescriptionDto(
                            prescription.getId(),
                            "Updated by Doctor",
                            3,
                            "Updated by doctor description",
                            "THERAPY",
                            app.getId()
                    );

                    // act and assert
                    this.mockMvc.perform(
                                    MockMvcRequestBuilders
                                            .put(ApiEndpoints.API_PRESCRIPTION_BY_ID, prescription.getId())
                                            .with(csrf()).with(user(userDoctor))
                                            .contentType(MediaType.APPLICATION_JSON)
                                            .content(this.dtoHelper.asJsonString(updateDto)))
                            .andExpectAll(
                                    status().isNoContent(),
                                    result -> {
                                        // assert
                                        final Prescription updatedPres = this.presRepo.findById(prescription.getId()).orElseThrow();
                                        assertEquals(updateDto.getName(), updatedPres.getName(), "Prescription name should be updated");
                                    }
                            );
                }
            }
        }
    }

    @Test
    void shouldThrowAForbiddenExceptionWhenDoctorDoesNotOwnAppointmentAndTriesToUpdatePrescription() throws Exception {
        for (final Doctor doctor : this.doctors) {
            final CustomUser userDoctor = this.securityHelper.getLoggedInUser(doctor.getEmail(), UserRole.DOCTOR);

            // Find appointments NOT owned by this doctor
            final List<Appointment> otherDoctorApps = this.appointments.stream()
                    .filter(appointment -> !appointment.getDoctor().getId().equals(doctor.getId()))
                    .toList();

            for (final Appointment app : otherDoctorApps) {
                if (!app.getPrescriptions().isEmpty()) {
                    final Prescription prescription = app.getPrescriptions().getFirst();
                    final PrescriptionDto updateDto = new PrescriptionDto(
                            prescription.getId(),
                            "Unauthorized Update",
                            1,
                            "Unauthorized description",
                            "MEDICATION",
                            app.getId()
                    );

                    // act and assert
                    this.mockMvc.perform(
                                    MockMvcRequestBuilders
                                            .put(ApiEndpoints.API_PRESCRIPTION_BY_ID, prescription.getId())
                                            .with(csrf()).with(user(userDoctor))
                                            .contentType(MediaType.APPLICATION_JSON)
                                            .content(this.dtoHelper.asJsonString(updateDto)))
                            .andExpect(status().isForbidden());
                }
            }
        }
    }

    @Test
    void shouldThrowAForbiddenExceptionWhenPatientTriesToUpdatePrescription() throws Exception {
        for (final Patient patient : this.patients) {
            final CustomUser userPatient = this.securityHelper.getLoggedInUser(patient.getEmail(), UserRole.PATIENT);

            final Appointment app = this.appointments.getFirst();
            if (!app.getPrescriptions().isEmpty()) {
                final Prescription prescription = app.getPrescriptions().getFirst();
                final PrescriptionDto updateDto = new PrescriptionDto(
                        prescription.getId(),
                        "Patient Update Attempt",
                        1,
                        "Patient description",
                        "MEDICATION",
                        app.getId()
                );

                // act and assert
                this.mockMvc.perform(
                                MockMvcRequestBuilders
                                        .put(ApiEndpoints.API_PRESCRIPTION_BY_ID, prescription.getId())
                                        .with(csrf()).with(user(userPatient))
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(this.dtoHelper.asJsonString(updateDto)))
                        .andExpect(status().isForbidden());
            }
        }
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldBeAbleToDeletePrescriptionAsAdmin() throws Exception {
        final Appointment appointment = this.appointments.getFirst();
        final Prescription prescription = appointment.getPrescriptions().getFirst();

        // act
        this.mockMvc.perform(
                        MockMvcRequestBuilders
                                .delete(ApiEndpoints.API_PRESCRIPTION_BY_ID, prescription.getId())
                                .with(csrf()))
                .andExpectAll(
                        status().isNoContent(),
                        result -> {
                            // assert
                            assertFalse(this.presRepo.existsById(prescription.getId()), "Prescription should not exist after deletion by admin: " + prescription.getId());
                        }
                );
    }


    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldThrowNotFoundExceptionWhenPrescriptionDoesNotExistForDelete() throws Exception {
        // act and assert
        this.mockMvc.perform(
                        MockMvcRequestBuilders
                                .delete(ApiEndpoints.API_PRESCRIPTION_BY_ID, 99_999)
                                .with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldBeAbleToDeletePrescriptionIfIOwnAppointmentAsDoctor() throws Exception {
        for (final Doctor doctor : this.doctors) {
            final CustomUser userDoctor = this.securityHelper.getLoggedInUser(doctor.getEmail(), UserRole.DOCTOR);

            // Find appointments owned by this doctor
            final List<Appointment> doctorApps = this.appointments.stream()
                    .filter(appointment -> appointment.getDoctor().getId().equals(doctor.getId()))
                    .toList();

            for (final Appointment app : doctorApps) {
                for (final Prescription pres : app.getPrescriptions()) {
                    // act
                    this.mockMvc.perform(
                                    MockMvcRequestBuilders
                                            .delete(ApiEndpoints.API_PRESCRIPTION_BY_ID, pres.getId())
                                            .with(csrf()).with(user(userDoctor)))
                            .andExpectAll(
                                    status().isNoContent(),
                                    result -> {
                                        // assert
                                        assertFalse(this.presRepo.existsById(pres.getId()), "Prescription should not exist after deletion by doctor: " + doctor.getEmail() + " and appointment: " + app.getId() + " and prescription: " + pres.getId());
                                    }
                            );
                }
            }
        }
    }

    @Test
    void shouldThrowAForbiddenExceptionWhenDoctorDoesNotOwnAppointmentAndTriesToDeletePrescription() throws Exception {
        for (final Doctor doctor : this.doctors) {
            final CustomUser userDoctor = this.securityHelper.getLoggedInUser(doctor.getEmail(), UserRole.DOCTOR);

            // Find appointments NOT owned by this doctor
            final List<Appointment> otherDoctorApps = this.appointments.stream()
                    .filter(appointment -> !appointment.getDoctor().getId().equals(doctor.getId()))
                    .toList();

            for (final Appointment appointment : otherDoctorApps) {
                for (final Prescription prescription : appointment.getPrescriptions()) {
                    // act and assert
                    this.mockMvc.perform(
                                    MockMvcRequestBuilders
                                            .delete(ApiEndpoints.API_PRESCRIPTION_BY_ID, prescription.getId())
                                            .with(csrf()).with(user(userDoctor)))
                            .andExpectAll(
                                    status().isForbidden(),
                                    result -> {
                                        // assert - prescription should still exist
                                        assertTrue(this.presRepo.existsById(prescription.getId()), "Prescription should still exist for doctor: " + doctor.getEmail() + " and appointment: " + appointment.getId() + " and prescription: " + prescription.getId());
                                    }
                            );
                }
            }
        }
    }

    @Test
    void shouldThrowAForbiddenExceptionWhenPatientTriesToDeletePrescription() throws Exception {
        for (final Patient patient : this.patients) {
            final CustomUser userPatient = this.securityHelper.getLoggedInUser(patient.getEmail(), UserRole.PATIENT);

            final Appointment appointment = this.appointments.getFirst();
            for (final Prescription prescription : appointment.getPrescriptions()) {

                // act and assert
                this.mockMvc.perform(
                                MockMvcRequestBuilders
                                        .delete(ApiEndpoints.API_PRESCRIPTION_BY_ID, prescription.getId())
                                        .with(csrf()).with(user(userPatient)))
                        .andExpectAll(
                                status().isForbidden(),
                                result -> {
                                    // assert - patient should not be able to delete the prescription
                                    assertTrue(this.presRepo.existsById(prescription.getId()), "Prescription should still exist for patient: " + patient.getEmail() + " and appointment: " + appointment.getId() + " and prescription: " + prescription.getId());
                                }
                        );
            }
        }
    }

    @Test
    void shouldThrowAForbiddenExceptionIfNotLoggedInForDelete() throws Exception {
        // arrange
        final Appointment appointment = this.appointments.getFirst();
        final Prescription prescription = appointment.getPrescriptions().getFirst();

        // act and assert
        this.mockMvc.perform(
                        MockMvcRequestBuilders
                                .delete(ApiEndpoints.API_PRESCRIPTION_BY_ID, prescription.getId())
                                .with(csrf()))
                .andExpect(status().isForbidden());
    }
}