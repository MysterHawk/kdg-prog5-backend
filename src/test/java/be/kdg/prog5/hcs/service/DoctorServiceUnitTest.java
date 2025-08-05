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
import be.kdg.prog5.hcs.domain.Doctor;
import be.kdg.prog5.hcs.domain.enums.UserRole;
import be.kdg.prog5.hcs.domain.exception.NotFoundException;
import be.kdg.prog5.hcs.repository.DoctorRepository;
import be.kdg.prog5.hcs.security.UserService;
import be.kdg.prog5.hcs.webapi.dto.mapper.DoctorMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit test class for the DoctorService.
 */
@SuppressWarnings("PMD.TooManyStaticImports")
class DoctorServiceUnitTest {
    /**
     * Service class for managing doctors.
     */
    private DoctorService doctorService;
    /**
     * Repository for accessing doctor data.
     */
    private DoctorRepository doctorRepository;

    @BeforeEach
    void setUp() {
        doctorRepository = mock(DoctorRepository.class);
        final DoctorMapper doctorMapper = mock(DoctorMapper.class);
        doctorService = new DoctorService(doctorRepository, mock(UserService.class), doctorMapper);
    }

    /**
     * Default constructor for the DoctorServiceUnitTest class.
     */
    public DoctorServiceUnitTest() {
        // Default constructor for the test class
    }

    //
    // Tests for getAllDoctorsEntities method
    //

    @Test
    void shouldGetAllDoctorsAsAdmin() {
        // Arrange
        final Doctor doctor1 = new Doctor();
        final Doctor doctor2 = new Doctor();
        final Doctor doctor3 = new Doctor();

        // Mock the necessary methods and data here
        when(doctorRepository.findAll()).thenReturn(List.of(doctor1, doctor2, doctor3));

        // Act
        final List<Doctor> allDoctors = doctorService.getAllDoctorsEntities(UserRole.ADMIN, null);

        // Assert
        // Verify that the returned list contains all doctors and is not empty
        assertAll(
                () -> assertEquals(3, allDoctors.size(), "should return 3 doctors"),
                () -> assertEquals(doctor1, allDoctors.getFirst(), "First doctor should be doctor1"),
                () -> assertEquals(doctor2, allDoctors.get(1), "Second doctor should be doctor2"),
                () -> assertEquals(doctor3, allDoctors.get(2) , "Third doctor should be doctor3")
        );
    }

    @Test
    void shouldGetAllDoctorsAsPatient() {
        // Arrange
        final Doctor doctor1 = new Doctor();
        final Doctor doctor2 = new Doctor();
        final Doctor doctor3 = new Doctor();

        // Mock the necessary methods and data here
        when(doctorRepository.findAll()).thenReturn(List.of(doctor1, doctor2, doctor3));

        // Act
        final List<Doctor> allDoctors = doctorService.getAllDoctorsEntities(UserRole.PATIENT, null);

        // Assert
        // Verify that the returned list contains all doctors and is not empty
        assertAll(
                () -> assertEquals(3, allDoctors.size(), "should return 3 doctors"),
                () -> assertEquals(doctor1, allDoctors.getFirst(), "First doctor should be doctor1"),
                () -> assertEquals(doctor2, allDoctors.get(1), "Second doctor should be doctor2"),
                () -> assertEquals(doctor3, allDoctors.get(2) , "Third doctor should be doctor3")
        );
    }

    @Test
    void shouldGetAllDoctorsAsGuest() {
        // Arrange
        final Doctor doctor1 = new Doctor();
        final Doctor doctor2 = new Doctor();
        final Doctor doctor3 = new Doctor();

        // Mock the necessary methods and data here
        when(doctorRepository.findAll()).thenReturn(List.of(doctor1, doctor2, doctor3));

        // Act
        final List<Doctor> allDoctors = doctorService.getAllDoctorsEntities(UserRole.GUEST, null);

        // Assert
        // Verify that the returned list contains all doctors and is not empty
        assertAll(
                () -> assertEquals(3, allDoctors.size(), "should return 3 doctors"),
                () -> assertEquals(doctor1, allDoctors.getFirst(), "First doctor should be doctor1"),
                () -> assertEquals(doctor2, allDoctors.get(1), "Second doctor should be doctor2"),
                () -> assertEquals(doctor3, allDoctors.get(2) , "Third doctor should be doctor3")
        );
    }

    @Test
    void shouldFetchOnlyHimselfAsDoctorInGetAllDoctors() {
        // Arrange
        final Doctor doctor = new Doctor();

        // Mock the necessary methods and data here
        when(doctorRepository.findById(1)).thenReturn(Optional.of(doctor));

        // Act
        final List<Doctor> allDoctors = doctorService.getAllDoctorsEntities(UserRole.DOCTOR, 1);

        // Assert
        assertAll(
                () -> assertEquals(1, allDoctors.size(), "Should only return 1 doctor (the requested one)"),
                () -> assertEquals(doctor, allDoctors.getFirst(), "Should return only the doctor himself"),
                // Verify that the repository was called to find the doctor by ID
                () -> verify(doctorRepository, never()).findAll()
        );
    }

    @Test
    void shouldThrowExceptionInGetAllDoctorsWhenDoctorIdIsNullAsDoctor() {
        // Arrange
        final Integer invalidId = null;

        // Act and Assert
        assertAll(
                () -> assertThrows(
                        IllegalArgumentException.class,
                        () -> doctorService.getAllDoctorsEntities(UserRole.DOCTOR, invalidId),
                        "Doctor ID cannot be null when the role is DOCTOR"),
                // Verify that findAll() was NEVER called
                // (since Doctor role should only use findById)
                () -> verify(doctorRepository, never()).findAll(),
                // Verify that findById was never called with the null ID
                () -> verify(doctorRepository, never()).findById(invalidId)
        );
    }

    @Test
    void shouldThrowExceptionInGetAllDoctorsWhenDoctorIdIsInvalidAsDoctor() {
        // Arrange
        final Integer invalidId = 9999; // Assuming this ID does not exist

        // Act and Assert
        assertAll(
                () -> assertThrows(
                        NotFoundException.class,
                        () -> doctorService.getAllDoctorsEntities(UserRole.DOCTOR, invalidId),
                        "Doctor with ID 9999 does not exist"
                ),
                // Verify that findAll() was NEVER called
                // (since Doctor role should only use findById)
                () -> verify(doctorRepository, never()).findAll()
        );
    }

    @Test
    void shouldThrowExceptionInGetAllDoctorsWhenRoleIsNull() {
        // Arrange
        final UserRole nullRole = null;
        final Integer doctorId = 1; // Any valid ID

        // Act and Assert
        assertAll(
                () -> assertThrows(
                        NullPointerException.class,
                        () -> doctorService.getAllDoctorsEntities(nullRole, doctorId),
                        "UserRole cannot be null"
                ),
                // Verify that findAll() was NEVER called (since role is null)
                () -> verify(doctorRepository, never()).findAll()
        );
    }
}
