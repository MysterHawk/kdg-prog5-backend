package be.kdg.prog5.hcs;

import be.kdg.prog5.hcs.domain.*;
import be.kdg.prog5.hcs.domain.enums.Gender;
import be.kdg.prog5.hcs.domain.enums.PrescriptionType;
import be.kdg.prog5.hcs.domain.enums.UserRole;
import be.kdg.prog5.hcs.domain.exception.NotFoundException;
import be.kdg.prog5.hcs.repository.*;
import be.kdg.prog5.hcs.security.CustomUser;
import be.kdg.prog5.hcs.security.UserService;
import be.kdg.prog5.hcs.webapi.dto.AppointmentDto;
import be.kdg.prog5.hcs.webapi.dto.PatchAppointmentDto;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

import static be.kdg.prog5.hcs.constants.PrescriptionTestData.PRESCRIPTION_DESCRIPTIONS;
import static be.kdg.prog5.hcs.constants.PrescriptionTestData.PRESCRIPTION_NAMES;

@Component
public class TestHelper {
    public static final String ADMIN_USER = "sarah_connor";
    public static final String DOCTOR_USER = "greg_house";
    public static final String PATIENT_USER = "john_doe";

    // used in the generation of prescriptions
    private final Random random = new Random();

    @Autowired
    private PrescriptionRepository prescriptionRepository;
    @Autowired
    private AppointmentRepository appointmentRepository;
    @Autowired
    private PatientRepository patientRepository;
    @Autowired
    private DoctorRepository doctorRepository;
    @Autowired
    private UserService userService;
    @Autowired
    private UserRepository userRepository;

    public void cleanUp() {
        this.prescriptionRepository.deleteAll();
        this.appointmentRepository.deleteAll();
        this.userRepository.deleteAll();
        this.patientRepository.deleteAll();
        this.doctorRepository.deleteAll();
    }

    private User createUser(final String name, final String surname, final Gender gender, final UserRole role) {
        return this.userService.createNewUser(
                name + "_" + surname,
                "pass",
                name + "." + surname + "@example.com",
                name,
                surname,
                gender,
                LocalDate.now(),
                role
        );
    }

    public List<Patient> createPatients() {
        final List<Patient> patients = new ArrayList<>();

        patients.add(this.createUser("john", "doe", Gender.MALE, UserRole.PATIENT).getPatient());
        patients.add(this.createUser("merlin", "monroe", Gender.FEMALE, UserRole.PATIENT).getPatient());
        patients.add(this.createUser("jane", "silverstone", Gender.OTHER, UserRole.PATIENT).getPatient());

        return patients;
    }

    public List<Doctor> createDoctors() {
        final List<Doctor> doctors = new ArrayList<>();

        doctors.add(this.createUser("greg", "house", Gender.MALE, UserRole.DOCTOR).getDoctor());
        doctors.add(this.createUser("amelia", "shepherd", Gender.FEMALE, UserRole.DOCTOR).getDoctor());
        doctors.add(this.createUser("alex", "karabiner", Gender.OTHER, UserRole.DOCTOR).getDoctor());
        doctors.add(this.createUser("jessica", "preston", Gender.FEMALE, UserRole.DOCTOR).getDoctor());

        return doctors;
    }

    public void createUserAdmin() {
        this.createUser("sarah", "connor", Gender.FEMALE, UserRole.ADMIN);
    }

    private Appointment createAppointment(final Doctor doctor, final Patient patient, final String location) {
        return this.appointmentRepository.save(new Appointment(
                        null,
                        doctor,
                        patient,
                        LocalDateTime.now(),
                        null,
                        location
                )
        );
    }

    public List<Appointment> createAppointments(final List<Doctor> doctors, final List<Patient> patients) {
        final List<Appointment> appointments = new ArrayList<>();

        final Doctor firstDoctor = doctors.getFirst();
        final Patient firstPatient = patients.getFirst();

        final Doctor secondDoctor = doctors.get(1);
        final Patient secondPatient = patients.get(1);

        final Doctor thirdDoctor = doctors.get(2);
        final Patient thirdPatient = patients.getLast();

        appointments.add(this.createAppointment(firstDoctor, firstPatient, "room 202"));
        appointments.add(this.createAppointment(firstDoctor, secondPatient, "room 203"));
        appointments.add(this.createAppointment(secondDoctor, firstPatient, "room 204"));
        appointments.add(this.createAppointment(secondDoctor, secondPatient, "room 205"));
        appointments.add(this.createAppointment(thirdDoctor, firstPatient, "room 206"));
        appointments.add(this.createAppointment(thirdDoctor, thirdPatient, "room 207"));

        return appointments;
    }

    public List<Appointment> createAppointmentsWithPrescriptions(List<Doctor> doctors, List<Patient> patients) {
        final List<Appointment> appointments = createAppointments(doctors, patients);
        return this.addPrescriptionsToAppointments(appointments);
    }

    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    // Convert object to JSON string
    public String asJsonString(final Object obj) {
        try {
            return this.objectMapper.writeValueAsString(obj);
        } catch (final JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    // Convert JSON string to List of AppointmentDto
    public List<AppointmentDto> convertJsonToAppointmentDto(final String jsonResponse) throws JsonProcessingException {
        return this.objectMapper.readValue(jsonResponse, new TypeReference<List<AppointmentDto>>() {});
    }

    public String getCurrentDate() {
        final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        return LocalDate.now().format(formatter);
    }

    public String getCurrentYear() {
        return String.valueOf(LocalDate.now().getYear());
    }

    public String getCurrentTime() {
        final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
        return LocalTime.now().format(formatter);
    }

    private Prescription createPrescription(final Appointment appointment) {
        final String randomName = PRESCRIPTION_NAMES[this.random.nextInt(PRESCRIPTION_NAMES.length)];
        final String randomDescription = PRESCRIPTION_DESCRIPTIONS[this.random.nextInt(PRESCRIPTION_DESCRIPTIONS.length)];
        final PrescriptionType type = PrescriptionType.values()[this.random.nextInt(PrescriptionType.values().length)];

        return this.prescriptionRepository.save(new Prescription(
                null,
                randomName,
                this.random.nextInt(1, 10),
                randomDescription,
                type,
                appointment)
        );
    }

    public List<List<Prescription>> createPrescriptions(final List<Appointment> appointments) {
        final List<List<Prescription>> prescriptions = new ArrayList<>();

        for (final Appointment appointment : appointments) {
            final List<Prescription> prescriptionList = new ArrayList<>();

            // Generate 2-5 prescriptions per appointment randomly
            final int numPrescriptions = this.random.nextInt(2, 6);

            for (int i = 0; i < numPrescriptions; i++) {
                prescriptionList.add(this.createPrescription(appointment));
            }

            prescriptions.add(prescriptionList);
        }

        return prescriptions;
    }

    public List<Appointment> addPrescriptionsToAppointments(final List<Appointment> appointments) {
        final List<Appointment> updatedAppointments  = new ArrayList<>();

        for (final Appointment appointment : appointments) {
            final List<Prescription> prescriptionList = new ArrayList<>();

            // Generate 1-5 prescriptions per appointment randomly
            final int numPrescriptions = this.random.nextInt(1, 6);

            for (int i = 0; i < numPrescriptions; i++) {
                prescriptionList.add(this.createPrescription(appointment));
            }
            appointment.setPrescriptions(prescriptionList);
            updatedAppointments.add(appointment);
        }

        return updatedAppointments;
    }

    public CustomUser getLoggedInUser(){
        return (CustomUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    public CustomUser getLoggedInUser(final String email, final UserRole role) throws IllegalArgumentException{
        final User user;

        if(role.isPatient())
            user = this.userRepository.findByPatientEmail(email).orElseThrow(
                    () -> NotFoundException.forPatient(email)
            );
        else if (role.isDoctor()) {
            user = this.userRepository.findByDoctorEmail(email).orElseThrow(
                    () -> NotFoundException.forDoctor(email)
            );
        }
        else{
            throw new IllegalArgumentException("Admin/other role is not supported");
        }


        final Set<GrantedAuthority> authorities = new HashSet<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));

        final Integer doctorId = (user.getDoctor() != null) ? user.getDoctor().getId() : null;
        final Integer patientId = (user.getPatient() != null) ? user.getPatient().getId() : null;

        return new CustomUser(
                user.getId(),
                user.getUsername(),
                user.getPassword(),
                authorities,
                patientId,
                doctorId,
                user.getRole()
        );
    }

    private static String formatDateTime(final LocalDateTime dateTime) {
        return dateTime == null ? null : dateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    // Helper method to create PatchAppointmentDto
    public PatchAppointmentDto createPatchAppointmentDto(final Integer doctorId, final Integer patientId,
                                                         final LocalDateTime dateTime, final String location) {
        final PatchAppointmentDto dto = new PatchAppointmentDto();
        // Set fields based on your actual DTO structure
        // This is a placeholder - adjust according to your actual DTO implementation
        dto.setDoctorId(doctorId);
        dto.setPatientId(patientId);
        dto.setDateAppointment(formatDateTime(dateTime));
        dto.setLocation(location);
        return dto;
    }
}
