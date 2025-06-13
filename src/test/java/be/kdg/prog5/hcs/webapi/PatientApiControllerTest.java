package be.kdg.prog5.hcs.webapi;

import be.kdg.prog5.hcs.TestHelper;
import be.kdg.prog5.hcs.constants.ApiEndpoints;
import be.kdg.prog5.hcs.domain.Doctor;
import be.kdg.prog5.hcs.domain.Patient;
import be.kdg.prog5.hcs.domain.enums.UserRole;
import be.kdg.prog5.hcs.helpers.DtoHelper;
import be.kdg.prog5.hcs.helpers.SecurityHelper;
import be.kdg.prog5.hcs.repository.PatientRepository;
import be.kdg.prog5.hcs.repository.UserRepository;
import be.kdg.prog5.hcs.security.CustomUser;
import be.kdg.prog5.hcs.webapi.dto.PatchPatientDto;
import be.kdg.prog5.hcs.webapi.dto.mapper.PatientMapper;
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
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Unit tests for the PatientApiController class.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@SuppressWarnings({"PMD.TooManyMethods", "PMD.TooManyStaticImports", "PMD.ExcessiveImports", "PMD.AvoidInstantiatingObjectsInLoops"})
class PatientApiControllerTest {
    /**
     * MockMvc instance for testing the API endpoints
     */
    @Autowired
    private MockMvc mockMvc;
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
     * Repository for managing patient data persistence
     */
    @Autowired
    private PatientRepository patRepo;
    /**
     * Repository for managing user authentication data
     */
    @Autowired
    private UserRepository userRepo;
    /**
     * Mapper for converting between Patient and PatchPatientDto objects
     */
    @Autowired
    private PatientMapper patMapper;

    /**
     * List of doctors used in the tests
     */
    private List<Doctor> doctors;
    /**
     * List of patients used in the tests
     */
    private List<Patient> patients;

    /**
     * Constructor for PatientApiControllerTest.
     */
    public PatientApiControllerTest() {
        patients = new ArrayList<>();
        doctors = new ArrayList<>();
    }

    @BeforeEach
    void setUp() {
        this.patients = this.testHelper.createPatients();
        this.doctors = this.testHelper.createDoctors();
        this.testHelper.createUserAdmin();
    }

    @AfterEach
    void tearDown() {
        this.testHelper.cleanUp();
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldBeAbleToUpdatePatientAsAdmin() throws Exception {
        // arrange
        final Patient patient = this.patients.getFirst();
        final PatchPatientDto patchDto = new PatchPatientDto(
                "Angela",
                "Doe",
                "asd@asd.be",
                "MALE",
                "2014-02-14");
        // act
        this.mockMvc.perform(
                        MockMvcRequestBuilders
                                .patch(ApiEndpoints.API_PATIENT_BY_ID, patient.getId()).with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(this.dtoHelper.asJsonString(patchDto)))
                .andExpectAll(
                        status().isNoContent(),
                        result -> {
                            // assert
                            final Patient updatedPatient = this.patRepo.findById(patient.getId()).orElseThrow();
                            final Patient expectedPatient = this.patMapper.patchDtoToPatient(patchDto);
                            expectedPatient.setId(patient.getId());

                            assertEquals(expectedPatient, updatedPatient, "Patient was not updated correctly, database: " + updatedPatient + ", expected: " + expectedPatient + ".");
                        }
                );
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldThrowConflictErrorIfEmailAlreadyExistsDuringUpdate() throws Exception {
        for (final Patient patient : this.patients) {
            // arrange
            final Patient otherPatient = this.patients.stream().filter(d -> !d.getId().equals(patient.getId())).findFirst().orElseThrow();
            final PatchPatientDto patchDto = new PatchPatientDto();
            patchDto.setEmail(otherPatient.getEmail());
            // act
            this.mockMvc.perform(
                            MockMvcRequestBuilders
                                    .patch(ApiEndpoints.API_PATIENT_BY_ID, patient.getId()).with(csrf())
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(this.dtoHelper.asJsonString(patchDto)))
                    .andExpectAll(
                            status().isConflict(),
                            result -> {
                                // assert
                                final Patient updatedPatient = this.patRepo.findById(patient.getId()).orElseThrow();
                                // assert that the patient has not been updated
                                assertEquals(patient, updatedPatient, "Patient was updated even though conflict on email");
                            }
                    );
        }
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldThrowAnNotFoundExceptionIfPatientDoesNotExist() throws Exception {
        // arrange
        final PatchPatientDto patchDto = new PatchPatientDto();
        patchDto.setName("Mike");
        // act and assert
        this.mockMvc.perform(
                        MockMvcRequestBuilders
                                .patch(ApiEndpoints.API_PATIENT_BY_ID, 99_999).with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(this.dtoHelper.asJsonString(patchDto)))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldThrowAForbiddenExceptionIfNotLoggedIn() throws Exception {
        // arrange
        final Patient patient = this.patients.getFirst();
        final PatchPatientDto patchDto = new PatchPatientDto();
        patchDto.setName("Antony");
        // act and assert
        this.mockMvc.perform(
                        MockMvcRequestBuilders
                                .patch(ApiEndpoints.API_PATIENT_BY_ID, patient.getId()).with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(this.dtoHelper.asJsonString(patchDto)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldThrowAUserErrorIfJsonIsInvalid() throws Exception {
        // arrange
        final Patient patient = this.patients.getFirst();
        final String malformedJson = "{ \"name\": invalid_json }";
        // act and assert
        this.mockMvc.perform(
                        MockMvcRequestBuilders
                                .patch(ApiEndpoints.API_PATIENT_BY_ID, patient.getId()).with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(malformedJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldThrowValidationExceptionForInvalidPatientDataDuringUpdate() throws Exception {
        // Arrange
        final Patient patient = this.patients.getFirst();

        final PatchPatientDto invalidDto = new PatchPatientDto(
                "",        // name - blank
                "",        // surname - blank
                "asd",     // invalid email
                "M",       // invalid gender (assuming only MALE, FEMALE, OTHER)
                "2"        // invalid date format
        );

        // Act & Assert
        this.mockMvc.perform(MockMvcRequestBuilders.patch(ApiEndpoints.API_PATIENT_BY_ID, patient.getId()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(this.dtoHelper.asJsonString(invalidDto)))
                .andExpectAll(
                        status().isBadRequest(),
                        jsonPath("$.errors.name").value("Name must not be blank"),
                        jsonPath("$.errors.surname").value("Surname must not be blank"),
                        jsonPath("$.errors.email").value("Email should be valid"),
                        jsonPath("$.errors.gender").value("Gender must be MALE, FEMALE or OTHER"),
                        jsonPath("$.errors.birthDate").value("Birth date must be in format yyyy-MM-dd")
                );
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldThrowExceptionForNullOrEmptyRequestBodyInUpdatePatient() throws Exception {
        // arrange
        final Patient patient = this.patients.getFirst();
        // act and assert
        this.mockMvc.perform(
                        MockMvcRequestBuilders
                                .patch(ApiEndpoints.API_PATIENT_BY_ID, patient.getId()).with(csrf())
                                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldHandlePartialUpdatesCorrectly() throws Exception {
        // arrange
        final Patient patient = this.patients.getFirst();
        final PatchPatientDto patchDto = new PatchPatientDto();
        patchDto.setName("Veronika");
        // act and assert
        this.mockMvc.perform(
                        MockMvcRequestBuilders
                                .patch(ApiEndpoints.API_PATIENT_BY_ID, patient.getId()).with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(this.dtoHelper.asJsonString(patchDto)))
                .andExpectAll(
                        status().isNoContent(),
                        result -> {
                            // assert
                            final Patient updatedPatient = this.patRepo.findById(patient.getId()).orElseThrow();
                            assertEquals(updatedPatient.getName(), patchDto.getName(), "Patients was not updated correctly, name is not the same.");
                        }
                );
    }

    @Test
    void shouldBeAbleToUpdatePatientAsDoctor() throws Exception {
        for (final Doctor doctor : this.doctors) {
            // arrange
            final CustomUser userDoctor = this.securityHelper.getLoggedInUser(doctor.getEmail(), UserRole.DOCTOR);

            for (final Patient patient : this.patients) {
                final PatchPatientDto patchDto = new PatchPatientDto();
                patchDto.setName("Bella");
                patchDto.setSurname("Smith");
                // act and assert
                this.mockMvc.perform(
                                MockMvcRequestBuilders
                                        .patch(ApiEndpoints.API_PATIENT_BY_ID, patient.getId())
                                        .with(csrf()).with(user(userDoctor))
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(this.dtoHelper.asJsonString(patchDto)))
                        .andExpectAll(
                                status().isNoContent(),
                                result -> {
                                    final Patient updatedPatient = this.patRepo.findById(patient.getId()).orElseThrow();
                                    assertEquals(patchDto.getName(), updatedPatient.getName(),
                                            "Patient name was not updated correctly");
                                    assertEquals(patchDto.getSurname(), updatedPatient.getSurname(),
                                            "Patient surname was not updated correctly");
                                }
                        );
            }
        }
    }

    @Test
    void shouldBeAbleToUpdatePatientAsPatientIfItself() throws Exception {
        for (final Patient patient : this.patients) {
            // arrange
            final CustomUser userPatient = this.securityHelper.getLoggedInUser(patient.getEmail(), UserRole.PATIENT);
            final PatchPatientDto patchDto = new PatchPatientDto();
            patchDto.setName("Victoria");
            patchDto.setSurname("Smith");
            // act and assert
            // act & assert
            this.mockMvc.perform(
                            MockMvcRequestBuilders
                                    .patch(ApiEndpoints.API_PATIENT_BY_ID, patient.getId())
                                    .with(csrf()).with(user(userPatient))
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(this.dtoHelper.asJsonString(patchDto)))
                    .andExpectAll(
                            status().isNoContent(),
                            result -> {
                                final Patient updatedPatient = this.patRepo.findById(patient.getId()).orElseThrow();
                                assertEquals(patchDto.getName(), updatedPatient.getName(),
                                        "Patients name was not updated correctly");
                                assertEquals(patchDto.getSurname(), updatedPatient.getSurname(),
                                        "Patients name was not updated correctly");
                            }
                    );
        }
    }

    @Test
    void shouldNotBeAbleToUpdatePatientAsPatientIfNotItself() throws Exception {
        for (final Patient patient : this.patients) {
            // arrange
            final CustomUser userPatient = this.securityHelper.getLoggedInUser(patient.getEmail(), UserRole.PATIENT);
            final PatchPatientDto patchDto = new PatchPatientDto();
            patchDto.setName("John");
            patchDto.setSurname("Smith");

            final Patient otherPatient = this.patients.stream().filter(d -> !d.getId().equals(patient.getId())).findFirst().orElseThrow();
            // act and assert
            this.mockMvc.perform(
                            MockMvcRequestBuilders
                                    .patch(ApiEndpoints.API_PATIENT_BY_ID, otherPatient.getId())
                                    .with(csrf()).with(user(userPatient))
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(this.dtoHelper.asJsonString(patchDto)))
                    .andExpectAll(
                            status().isForbidden(),
                            result -> {
                                // assert that the patient was not updated
                                final Patient stayedTheSame = this.patRepo.findById(otherPatient.getId()).orElseThrow();
                                assertEquals(otherPatient, stayedTheSame, "Patients was updated even though the user was not the patient itself. Expected: " + otherPatient + ", Actual: " + stayedTheSame + ".");
                            }
                    );
        }
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldIBeAbleToDeletePatientAsAdmin() throws Exception {
        for (final Patient patient : this.patients) {
            // arrange
            final CustomUser userPatient = this.securityHelper.getLoggedInUser(patient.getEmail(), UserRole.PATIENT);
            // act
            this.mockMvc.perform(
                            MockMvcRequestBuilders
                                    .delete(ApiEndpoints.API_PATIENT_BY_ID, patient.getId())
                                    .with(csrf()))
                    .andExpectAll(
                            status().isNoContent(),
                            result -> {
                                // check for patient/user entity if they still exist in the database
                                assertFalse(this.patRepo.existsById(patient.getId()), "Patient was not deleted correctly.");
                                assertFalse(this.userRepo.existsById(userPatient.getId()), "User was not deleted correctly.");
                            }
                    );
        }
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldThrowAnNotFoundExceptionIfPatientDoesNotExistWhenDeleting() throws Exception {
        // act and assert
        this.mockMvc.perform(
                        MockMvcRequestBuilders
                                .delete(ApiEndpoints.API_PATIENT_BY_ID, 9999)
                                .with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldThrowAForbiddenExceptionIfNotLoggedInWhenDeleting() throws Exception {
        // arrange
        final Patient patient = this.patients.getFirst();
        // act and assert
        this.mockMvc.perform(
                        MockMvcRequestBuilders
                                .delete(ApiEndpoints.API_PATIENT_BY_ID, patient.getId())
                                .with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldThrowAForbiddenExceptionAsDoctorWhenDeleting() throws Exception {
        // arrange
        for (final Doctor doctor : this.doctors) {
            for (final Patient patient : this.patients) {
                final CustomUser userDoctor = this.securityHelper.getLoggedInUser(doctor.getEmail(), UserRole.DOCTOR);
                // act and assert
                this.mockMvc.perform(
                                MockMvcRequestBuilders
                                        .delete(ApiEndpoints.API_PATIENT_BY_ID, patient.getId())
                                        .with(csrf()).with(user(userDoctor)))
                        .andExpect(status().isForbidden());
            }
        }
    }

    @Test
    void shouldThrowAForbiddenExceptionAsPatientWhenDeleting() throws Exception {
        // arrange
        for (final Patient patient : this.patients) {
            final CustomUser userPatient = this.securityHelper.getLoggedInUser(patient.getEmail(), UserRole.PATIENT);
            for (final Patient patientToDelete : this.patients) {
                // act and assert
                this.mockMvc.perform(
                                MockMvcRequestBuilders
                                        .delete(ApiEndpoints.API_PATIENT_BY_ID, patientToDelete.getId())
                                        .with(csrf()).with(user(userPatient)))
                        .andExpect(status().isForbidden());
            }
        }
    }
}