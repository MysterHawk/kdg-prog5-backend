package be.kdg.prog5.hcs.webapi;

import static be.kdg.prog5.hcs.constants.TestUsers.ADMIN_USER;
import static be.kdg.prog5.hcs.constants.TestUsers.DOCTOR_USER;
import static be.kdg.prog5.hcs.constants.TestUsers.PATIENT_USER;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import be.kdg.prog5.hcs.TestHelper;
import be.kdg.prog5.hcs.domain.exception.ConflictException;
import be.kdg.prog5.hcs.service.DoctorService;
import be.kdg.prog5.hcs.webapi.dto.DoctorDto;
import be.kdg.prog5.hcs.webapi.dto.NewDoctorDto;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.security.test.context.support.TestExecutionEvent;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

/**
 * Unit test class for the DoctorApiController.
 */
@SpringBootTest
@ActiveProfiles("test")
@SuppressWarnings("PMD.TooManyStaticImports")
class DoctorApiControllerUnitTest {
    /**
     * Autowired bean for the DoctorApiController, which we are testing
     */
    @Autowired
    private DoctorApiController sut;
    /**
     * Mockito bean for the DoctorService, allowing us to mock its behavior
     */
    @MockitoBean
    private DoctorService doctorService;

    /**
     * Helper class for test setup and utilities
     */
    @Autowired
    private TestHelper testHelper;

    /**
     * Default constructor for the DoctorApiControllerUnitTest class.
     */
    public DoctorApiControllerUnitTest() {
        // Default constructor for the test class
    }

    /**
     * @param email the email address of the doctor to be created
     * @return a NewDoctorDto for testing purposes
     */
    private NewDoctorDto createNewDoctorDto(final String email) {
        return new NewDoctorDto(
                "John",
                "Doe",
                email,
                "MALE",
                "1999-01-01");
    }

    /**
     * @return a NewDoctorDto object with a default email address
     */
    private NewDoctorDto createNewDoctorDto() {
        return createNewDoctorDto("john.doe@example.com");
    }

    @BeforeEach
    void setUp() {
        // this is set up is only for the security context, not for the controller.
        // The controller is tested with Mockito!
        this.testHelper.createPatients();
        this.testHelper.createDoctors();
        this.testHelper.createUserAdmin();
    }

    @AfterEach
    void tearDown() {
        this.testHelper.cleanUp();
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldAddDoctorAsAdmin() {
        // Arrange
        final NewDoctorDto newDoctorDto = this.createNewDoctorDto();
        // Create a DTO for adding a doctor and mock the service call.
        final DoctorDto expectedDoctor = new DoctorDto(1, "John", "Doe", "john.doe@example", "MALE", "1999-01-01");

        // Mock the service to return the expected doctor when createDoctor is called.
        when(doctorService.createDoctor(newDoctorDto)).thenReturn(expectedDoctor);

        // Act
        // Call the method to add a doctor.
        final ResponseEntity<DoctorDto> response = sut.createDoctor(newDoctorDto);

        // Assert
        assertAll(
                () -> assertEquals(HttpStatus.CREATED, response.getStatusCode(), "should return 201 Created status"),
                () -> assertNotNull(response.getBody(), "response body should not be null"),
                () -> assertEquals(expectedDoctor, response.getBody(), "should return the created doctor")
        );
    }

    @Test
    @WithUserDetails(value = ADMIN_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotBeAbleToCreateDoctorAsAdminWithDuplicateEmail() {
        // Arrange
        final NewDoctorDto newDoctorDto = this.createNewDoctorDto("greg.house@example.com");

        // Simulate duplicate conflict
        when(doctorService.createDoctor(newDoctorDto)).thenThrow(ConflictException.forDoctorEmail("greg.house@example.com"));

        // Act - Authorization should prevent this from reaching the service
        assertThrows(
                ConflictException.class, () -> sut.createDoctor(newDoctorDto),
                "should throw ConflictException for duplicate email"
        );
    }

    @Test
    @WithUserDetails(value = DOCTOR_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotBeAbleToCreateDoctorAsDoctor() {
        // Arrange
        final NewDoctorDto newDoctorDto = this.createNewDoctorDto();

        // Act - Authorization should prevent this from reaching the service
        assertAll(
                () -> assertThrows(
                        AuthorizationDeniedException.class, () -> sut.createDoctor(newDoctorDto),
                        "should throw AuthorizationDeniedException for unauthorized access"
                ),
                // Verify service was never called due to authorization failure
                () -> verify(doctorService, never()).createDoctor(newDoctorDto)
        );
    }

    @Test
    @WithUserDetails(value = PATIENT_USER, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldNotBeAbleToCreateDoctorAsPatient() {
        // Arrange
        final NewDoctorDto newDoctorDto = this.createNewDoctorDto();

        // Act - Authorization should prevent this from reaching the service
        assertAll(
                () -> assertThrows(
                        AuthorizationDeniedException.class, () -> sut.createDoctor(newDoctorDto),
                        "should throw AuthorizationDeniedException for unauthorized access"
                ),
                // Verify service was never called due to authorization failure
                () -> verify(doctorService, never()).createDoctor(newDoctorDto)
        );
    }
}
