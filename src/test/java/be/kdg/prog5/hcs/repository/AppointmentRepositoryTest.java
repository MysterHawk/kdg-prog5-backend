package be.kdg.prog5.hcs.repository;

import be.kdg.prog5.hcs.domain.*;
import be.kdg.prog5.hcs.domain.enums.Gender;
import be.kdg.prog5.hcs.domain.enums.PrescriptionType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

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

    private Appointment appointment;
    private Patient patient;
    private Doctor doctor;
    private final List<Prescription> prescriptions = new ArrayList<>();

    @BeforeEach
    void setUp() {
        this.patient = patientRepository.save(
                new Patient(
                        null,
                        "John",
                        "Doe",
                        "john.doe@example.com",
                        Gender.MALE,
                        LocalDate.now(),
                        null
                )
        );

        this.doctor = doctorRepository.save(
                new Doctor(
                        null,
                        "Jane",
                        "Doe",
                        "jane.doe@example.com",
                        Gender.FEMALE,
                        LocalDate.now(),
                        null
                )
        );

        this.appointment = appointmentRepository.save(new Appointment(
                        null,
                        doctor,
                        patient,
                        LocalDateTime.now(),
                        null,
                        "room 202"
                )
        );

        prescriptions.add(
                prescriptionRepository.save(new Prescription(
                        null,
                        "Paracetamol",
                        1,
                        "Take once a day",
                        PrescriptionType.MEDICATION,
                        appointment)
                )
        );

        prescriptions.add(prescriptionRepository.save(
                        new Prescription(
                                null,
                                "Rest",
                                1,
                                "Rest for 2 days",
                                PrescriptionType.MEDICAL_LEAVE,
                                appointment
                        )
                )
        );

        prescriptions.add(prescriptionRepository.save(
                        new Prescription(
                                null,
                                "Dietary supplement",
                                3,
                                "Take after meals",
                                PrescriptionType.DIET,
                                appointment
                        )
                )
        );
    }

    @AfterEach
    void tearDown() {
        prescriptionRepository.deleteAll();
        appointmentRepository.deleteAll();
        patientRepository.deleteAll();
        doctorRepository.deleteAll();
    }

    @Test
    void shouldRetrieveAppointmentWithAssociatedEntities() {
        // Arrange
        final Appointment fetchedAppointment  = appointmentRepository.searchAllAppointments("John").getFirst();

        // Assert
        assertEquals(this.doctor, fetchedAppointment.getDoctor());
        assertEquals(this.patient, fetchedAppointment.getPatient());
        // I had to use hashset because order matters in equals of list
        assertEquals(new HashSet<>(this.prescriptions), new HashSet<>(fetchedAppointment.getPrescriptions()));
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
        final Appointment toBeDeleted = appointmentRepository.findById(this.appointment.getId()).orElseThrow();

        // Act
        appointmentRepository.delete(toBeDeleted);

        // Assert
        assertTrue(appointmentRepository.findById(toBeDeleted.getId()).isEmpty());
        assertTrue(prescriptionRepository.findByAppointment(toBeDeleted).isEmpty());
        assertEquals(1, doctorRepository.findAll().size());
        assertEquals(1, patientRepository.findAll().size());
    }
}
