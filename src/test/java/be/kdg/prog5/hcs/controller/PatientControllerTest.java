package be.kdg.prog5.hcs.controller;

import be.kdg.prog5.hcs.TestHelper;
import be.kdg.prog5.hcs.constants.ApiEndpoints;
import be.kdg.prog5.hcs.constants.ModelAttributes;
import be.kdg.prog5.hcs.domain.Appointment;
import be.kdg.prog5.hcs.domain.Doctor;
import be.kdg.prog5.hcs.domain.Patient;
import be.kdg.prog5.hcs.domain.enums.UserRole;
import be.kdg.prog5.hcs.security.CustomUser;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.TestExecutionEvent;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.List;

import static be.kdg.prog5.hcs.TestHelper.ADMIN_USER;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
class PatientControllerTest {
    @Autowired
    private MockMvc mockMvc;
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

    // -- Helper Methods --

    private void assertPatientPageAttributes(final Patient patient, final List<Appointment> patientAppointments, final CustomUser user, final String description) throws Exception {
        assertAll(description,
                () -> assertNotNull(patient, "Patient should not be null."),
                () -> assertNotNull(patientAppointments, "Patient appointments should not be null."),
                () -> assertFalse(patientAppointments.isEmpty(), "Patient appointments should not be empty."),
                () -> assertNotNull(user, "User should not be null.")
        );

        this.mockMvc.perform(get(ApiEndpoints.PATIENT_BY_ID, patient.getId()).with(csrf()).with(user(user)))
                .andExpect(status().isOk())
                .andExpect(view().name(ModelAttributes.PATIENT))
                .andExpect(model().attributeExists(ModelAttributes.PATIENT))
                .andExpect(model().attributeExists(ModelAttributes.APPOINTMENTS))
                .andExpect(model().attribute(ModelAttributes.PATIENT, patient))
                .andExpect(model().attribute(ModelAttributes.APPOINTMENTS, hasSize(patientAppointments.size())));
    }

    private void assertPatientsPageAttribute(final CustomUser user) throws Exception {
        assertNotNull(user, "Test user should not be null.");

        // act and assert
        this.mockMvc.perform(get(ApiEndpoints.PATIENTS_BASE).with(csrf())
                        .with(user(user)))
                .andExpect(status().isOk())
                .andExpect(view().name("all_patients"))
                .andExpect(model().attributeExists(ModelAttributes.PATIENTS))
                .andExpect(model().attribute(ModelAttributes.PATIENTS, hasSize(this.patients.size())));
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void getPatientPageForEachPatientAsAdminShouldWork() throws Exception {
        // Test as an admin user - should have access to every patient
        // arrange
        final CustomUser adminUser = this.testHelper.getLoggedInUser();

        for (final Patient patient : this.patients) {
            final List<Appointment> patientAppointments = this.appointments.stream()
                    .filter(app -> app.getPatient().getId().equals(patient.getId()))
                    .toList();

            // act and assert
            this.assertPatientPageAttributes(patient, patientAppointments, adminUser, "Admin user should have access to patient page.");
        }
    }


    @Test
    void getPatientPageAsAnyDoctorForEachPatientShouldWork() throws Exception {
        // Test as each doctor user - each should have access to each patient

        // arrange
        for (final Doctor doctor : this.doctors) {
            final CustomUser doctorUser = this.testHelper.getLoggedInUser(doctor.getEmail(), UserRole.DOCTOR);

            for (final Patient patient : this.patients) {
                final List<Appointment> patientAppointments = this.appointments.stream()
                        .filter(app -> app.getPatient().getId().equals(patient.getId()))
                        .toList();

                // act and assert
                this.assertPatientPageAttributes(patient, patientAppointments, doctorUser, "Doctor user should have access to patient page.");
            }
        }
    }

    @Test
    void getPatientPageAsAnyPatientShouldHaveAccessToItsData() throws Exception {
        // Test as patient should have access to their data

        // arrange
        for (final Patient patient : this.patients) {
            final CustomUser patientUser = this.testHelper.getLoggedInUser(patient.getEmail(), UserRole.PATIENT);

            final List<Appointment> patientAppointments = this.appointments.stream()
                    .filter(app -> app.getPatient().getId().equals(patient.getId()))
                    .toList();

            // act and assert
            this.assertPatientPageAttributes(patient, patientAppointments, patientUser, "Patient should have access to patient page.");
        }
    }

    @Test
    void getPatientPageAsAnyPatientShouldNotHaveAccessToOtherPatientsData() throws Exception {
        // Test as a patient user accessing another patient's record - should be forbidden

        // arrange
        for (final Patient patient : this.patients) {
            // get logged in patient CustomUser
            final CustomUser patientUser = this.testHelper.getLoggedInUser(patient.getEmail(), UserRole.PATIENT);
            // get another patient with id different from the selected user
            final Patient targetPatient = this.patients.stream()
                    .filter(p -> !p.getId().equals(patient.getId()))
                    .findFirst()
                    .orElse(null);

            assertNotNull(targetPatient, "Target patient should not be null.");

            // act and assert
            this.mockMvc.perform(get(ApiEndpoints.PATIENT_BY_ID, targetPatient.getId()).with(csrf())
                            .with(user(patientUser)))
                    .andExpect(status().isForbidden());
        }
    }

    @Test
    void getPatientPageAsUnauthenticatedUserShouldRedirectToLogin() throws Exception {
        // Test with unauthenticated user - should redirect to log in

        // arrange
        final Patient testPatient = this.patients.getFirst();

        assertNotNull(testPatient, "Test patient should not be null.");

        // act and assert
        this.mockMvc.perform(get(ApiEndpoints.PATIENT_BY_ID, testPatient.getId()).with(csrf()))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void getPatientPageWithNotExistingIdShouldReturnNotFound() throws Exception {
        // Test with non-existent patient ID - should return error

        // arrange
        final CustomUser adminUser = this.testHelper.getLoggedInUser();

        assertNotNull(adminUser, "Admin test user should not be null.");

        // act and assert
        this.mockMvc.perform(get(ApiEndpoints.PATIENT_BY_ID, 99999).with(csrf())
                        .with(user(adminUser)))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void getPatientsPageAsAdminShouldWork() throws Exception {
        // Test as admin user - should have access to all patients
        // arrange
        final CustomUser adminUser = this.testHelper.getLoggedInUser();
        // act and assert
        this.assertPatientsPageAttribute(adminUser);
    }

    @Test
    void getPatientsPageAsAnyDoctorShouldWork() throws Exception {
        // Test as an admin user - should have access to all patients

        // arrange
        for (final Doctor doctor : this.doctors) {
            final CustomUser doctorUser = this.testHelper.getLoggedInUser(doctor.getEmail(), UserRole.DOCTOR);
            // act and assert
            this.assertPatientsPageAttribute(doctorUser);
        }
    }

    @Test
    void getPatientsPageAsAnyPatientShouldReturnForbidden() throws Exception {
        // Test as a patient user - should be forbidden

        // arrange
        for (final Patient patient : this.patients) {
            final CustomUser patientUser = this.testHelper.getLoggedInUser(patient.getEmail(), UserRole.PATIENT);
            assertNotNull(patientUser, "Patient test user should not be null.");

            // act and assert
            this.mockMvc.perform(get(ApiEndpoints.PATIENTS_BASE).with(csrf())
                            .with(user(patientUser)))
                    .andExpect(status().isForbidden());
        }
    }

    @Test
    void getPatientsPageAsUnauthenticatedUserShouldRedirectToLogin() throws Exception {
        // Test with unauthenticated user - should redirect to log in

        // act and assert
        this.mockMvc.perform(get(ApiEndpoints.PATIENTS_BASE).with(csrf()))
                .andExpect(status().is3xxRedirection());
    }
}