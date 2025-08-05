package be.kdg.prog5.hcs.service;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.List;
import java.util.Optional;
import be.kdg.prog5.hcs.domain.Patient;
import be.kdg.prog5.hcs.domain.enums.UserRole;
import be.kdg.prog5.hcs.domain.exception.NotFoundException;
import be.kdg.prog5.hcs.repository.PatientRepository;
import be.kdg.prog5.hcs.security.UserService;
import be.kdg.prog5.hcs.webapi.dto.mapper.PatientMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for the PatientService class.
 */
@SuppressWarnings("PMD.TooManyStaticImports")
class PatientServiceUnitTest {
    /**
     * Service for managing patients.
     */
    private PatientService patientService;
    /**
     * Repository for accessing patient data.
     */
    private PatientRepository patientRepository;

    /**
     * Default constructor for the PatientServiceUnitTest class.
     */
    public PatientServiceUnitTest() {
        // Default constructor for the test class
    }

    @BeforeEach
    void setUp() {
        patientRepository = mock(PatientRepository.class);
        final PatientMapper patientMapper = mock(PatientMapper.class);
        patientService = new PatientService(patientRepository, patientMapper, mock(UserService.class));
    }

    //
    // Tests for getAllPatientsEntities method
    //

    @Test
    void shouldGetAllPatientsAsAdmin() {
        // Arrange

        final Patient patient1 = new Patient();
        final Patient patient2 = new Patient();
        final Patient patient3 = new Patient();

        // Mock the necessary methods and data here
        when(patientRepository.findAll()).thenReturn(List.of(patient1, patient2, patient3));

        // Act
        final List<Patient> allPatients = patientService.getAllPatientsEntities(UserRole.ADMIN, null);


        // Assert
        // Verify that the returned list contains all patients and is not empty
        assertAll(
                () -> assertEquals(3, allPatients.size(), "should return 3 patients"),
                () -> assertEquals(patient1, allPatients.getFirst(), "First patient should be patient1"),
                () -> assertEquals(patient2, allPatients.get(1), "Second patient should be patient2"),
                () -> assertEquals(patient3, allPatients.get(2), "Third patient should be patient3")
        );
    }

    @Test
    void shouldGetAllPatientsAsDoctor() {
        // Arrange
        final Patient patient1 = new Patient();
        final Patient patient2 = new Patient();
        final Patient patient3 = new Patient();

        // Mock the necessary methods and data here
        when(patientRepository.findAll()).thenReturn(List.of(patient1, patient2, patient3));

        // Act
        final List<Patient> allPatients = patientService.getAllPatientsEntities(UserRole.DOCTOR, null);

        // Assert
        // Verify that the returned list contains all patients and is not empty
        assertAll(
                () -> assertEquals(3, allPatients.size(), "should return 3 patients"),
                () -> assertEquals(patient1, allPatients.getFirst(), "First patient should be patient1"),
                () -> assertEquals(patient2, allPatients.get(1), "Second patient should be patient2"),
                () -> assertEquals(patient3, allPatients.get(2), "Third patient should be patient3")
        );
    }

    @Test
    void shouldFetchOnlyHimselfWhenGetAllPatientsAsPatient() {
        // Arrange
        final Patient patient = new Patient();

        // Mock: Only return patient3 when searching for ID 3
        when(patientRepository.findById(3)).thenReturn(Optional.of(patient));

        // Act - Request patients as a PATIENT with ID 3
        final List<Patient> result = patientService.getAllPatientsEntities(UserRole.PATIENT, 3);

        // Assert
        assertAll(
                () -> assertEquals(1, result.size(), "Should only return 1 patient (the requested one)"),
                () -> assertEquals(patient, result.getFirst(), "Should return only patient3 (the requested patient)"),
                // Verify that findAll() was NEVER called
                // (since PATIENT role should only use findById)
                () -> verify(patientRepository, never()).findAll()
        );
    }

    @Test
    void shouldThrowExceptionWhenGetAllPatientsAsPatientWithNullIdAsPatient() {
        // Arrange
        final Integer invalidId = null;

        // Act & Assert
        assertAll(
                () -> assertThrows(
                        IllegalArgumentException.class,
                        () -> patientService.getAllPatientsEntities(UserRole.PATIENT, invalidId),
                        "Patient ID cannot be null when the role is PATIENT"
                ),
                // Verify that findAll() was NEVER called
                // (since PATIENT role should only use findById)
                () -> verify(patientRepository, never()).findAll(),
                // Verify that findById was never called with the null ID
                () -> verify(patientRepository, never()).findById(invalidId)
        );
    }

    @Test
    void shouldThrowExceptionWhenGetAllPatientsAsPatientWithInvalidIdAsPatient() {
        // Arrange
        final int invalidId = 9999; // An ID that does not exist

        // Act & Assert
        assertAll(
                () -> assertThrows(
                        NotFoundException.class,
                        () -> patientService.getAllPatientsEntities(UserRole.PATIENT, invalidId),
                        "Patient with ID 9999 should not exist"
                ),
                // Verify that findAll() was NEVER called
                // (since PATIENT role should only use findById)
                () -> verify(patientRepository, never()).findAll()
        );
    }

    @Test
    void shouldThrowExceptionWhenGetAllPatientsAsGuest() {
        // Arrange
        final UserRole guestRole = UserRole.GUEST;

        // Act & Assert
        assertAll(
                () -> assertThrows(
                        IllegalArgumentException.class,
                        () -> patientService.getAllPatientsEntities(guestRole, null),
                        "GUEST role cannot access patient data"
                ),
                // Verify that findAll() was never called
                // since GUEST should not access patient data
                () -> verify(patientRepository, never()).findAll()
        );
    }

    @Test
    void shouldThrowExceptionWhenGetAllPatientsWithRoleNull() {
        // Arrange
        final UserRole nullRole = null;

        // Act & Assert
        assertAll(
                () -> assertThrows(
                        NullPointerException.class,
                        () -> patientService.getAllPatientsEntities(nullRole, null),
                        "UserRole cannot be null"
                ),
                // Verify that findAll() was never called
                // since the role is null
                () -> verify(patientRepository, never()).findAll()
        );
    }
}
