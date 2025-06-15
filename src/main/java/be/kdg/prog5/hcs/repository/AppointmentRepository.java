package be.kdg.prog5.hcs.repository;

import be.kdg.prog5.hcs.domain.Appointment;
import be.kdg.prog5.hcs.domain.Doctor;
import be.kdg.prog5.hcs.domain.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * AppointmentRepository is the JPA repository for the Appointment entity.
 */
@Repository
@SuppressWarnings({"PMD.TooManyMethods", "PMD.ExcessivePublicCount"})
public interface AppointmentRepository extends JpaRepository<Appointment, Integer> {
    /**
     * @param doctor the doctor to find appointments for
     * @return a list of patients that have an appointment for the given doctor
     */
    @Query("select a.patient from Appointment a where a.doctor = ?1")
    List<Patient> findAllByDoctor(Doctor doctor);

    /**
     * @param patient the patient to find appointments for
     * @return a list of appointments for the given patient
     */
    List<Appointment> findAllByPatient(Patient patient);

    /**
     * @param appointment the appointment to find
     * @return the appointment with the given id
     */
    @Query("select a from Appointment a join fetch a.prescriptions p where a = ?1")
    Appointment findById(Appointment appointment);

    /**
     * @param searchTerm the search term to search for
     * @param patientId  the patient id to search for
     * @param doctorId   the doctor id to search for
     * @return a list of appointments that match the search term, patient id or doctor id
     */
    @Query("select a from Appointment a " +
            "left join fetch a.prescriptions " +
            "join fetch a.doctor " +
            "join fetch a.patient " +
            "where (:searchTerm is null or " +
            "   a.patient.name ilike %:searchTerm% or " +
            "   a.patient.surname ilike %:searchTerm% or " +
            "   a.patient.email ilike %:searchTerm% or " +
            "   a.doctor.name ilike %:searchTerm% or " +
            "   a.doctor.surname ilike %:searchTerm% or " +
            "   a.doctor.email ilike %:searchTerm% or " +
            "   lower(concat(a.patient.name, ' ', a.patient.surname)) like lower(concat('%', :searchTerm, '%')) or " +
            "   lower(concat(a.doctor.name, ' ', a.doctor.surname)) like lower(concat('%', :searchTerm, '%')) or " +
            "   to_char(a.dateAppointment, 'DD-MM-YYYY') ilike %:searchTerm% or " +
            "   to_char(a.dateAppointment, 'YYYY') ilike %:searchTerm% or " +
            "   to_char(a.dateAppointment, 'HH24:MI') ilike %:searchTerm% or " +
            "   a.location ilike %:searchTerm%) " +
            "and (:patientId is null or a.patient.id = :patientId) " +
            "and (:doctorId is null or a.doctor.id = :doctorId)")
    @SuppressWarnings("PMD.CommentSize")
    List<Appointment> searchAppointments(@Param("searchTerm") String searchTerm,
                                         @Param("patientId") Integer patientId,
                                         @Param("doctorId") Integer doctorId);

    /**
     * @param searchTerm search term
     * @param patientId  patient id
     * @return list of appointments
     */
    default List<Appointment> searchAllAppointmentsForPatient(final String searchTerm, final Integer patientId) {
        return searchAppointments(searchTerm, patientId, null);
    }

    /**
     * @param searchTerm - search term
     * @param doctorId   - doctor id
     * @return list of appointments
     */
    default List<Appointment> searchAllAppointmentsForDoctor(final String searchTerm, final Integer doctorId) {
        return searchAppointments(searchTerm, null, doctorId);
    }

    /**
     * @param searchTerm - search term
     * @return list of appointments
     */
    default List<Appointment> searchAllAppointments(final String searchTerm) {
        return searchAppointments(searchTerm, null, null);
    }

    /**
     * @param doctor          - doctor
     * @param patient         - patient
     * @param dateAppointment - date of appointment
     * @param location        - location
     * @return Optional of appointment
     */
    @Query("select a from Appointment a where a.doctor = :doctor and a.patient = :patient and DATE_TRUNC('second', CAST(a.dateAppointment AS timestamp)) = DATE_TRUNC('second', CAST(:dateAppointment AS timestamp)) and a.location = :location")
    Optional<Appointment> findByDoctorAndPatientAndDateAppointmentAndLocation(
            @Param("doctor") Doctor doctor,
            @Param("patient") Patient patient,
            @Param("dateAppointment") LocalDateTime dateAppointment,
            @Param("location") String location
    );

    /**
     * @param appointmentId - appointment id
     * @param patientId     - patient id
     * @return Optional of appointment
     */
    Optional<Appointment> findByIdAndPatientId(Integer appointmentId, Integer patientId);

    /**
     * @param appointmentId - appointment id
     * @param doctorId      - doctor id
     * @return Optional of appointment
     */
    Optional<Appointment> findByIdAndDoctorId(Integer appointmentId, Integer doctorId);

//    -- for testing --

    /**
     * @param doctor - doctor
     * @return list of appointments
     */
    List<Appointment> getAppointmentByDoctor(Doctor doctor);

    /**
     * @param patient - patient
     * @return list of appointments
     */
    List<Appointment> getAppointmentByPatient(Patient patient);

//    -- for admin testing on search appointments --

    /**
     * @param name - patient name
     * @return list of appointments
     */
    List<Appointment> findAllByPatientName(String name);

    /**
     * @param surname - patient surname
     * @return list of appointments
     */
    List<Appointment> findAllByPatientSurname(String surname);

    /**
     * @param email - patient email
     * @return list of appointments
     */
    List<Appointment> findAllByPatientEmail(String email);

    /**
     * @param name - doctor name
     * @return list of appointments
     */
    List<Appointment> findAllByDoctorName(String name);

    /**
     * @param surname - doctor surname
     * @return list of appointments
     */
    List<Appointment> findAllByDoctorSurname(String surname);

    /**
     * @param email - doctor email
     * @return list of appointments
     */
    List<Appointment> findAllByDoctorEmail(String email);

    /**
     * @param name    - patient name
     * @param surname - patient surname
     * @return list of appointments
     */
    List<Appointment> findAllByPatientNameAndPatientSurname(String name, String surname);

    /**
     * @param name    - doctor name
     * @param surname - doctor surname
     * @return list of appointments
     */
    List<Appointment> findAllByDoctorNameAndDoctorSurname(String name, String surname);

    /**
     * @param dateAppointment - date of appointment (DD-MM-YYYY)
     * @return list of appointments
     */
    @Query("SELECT a FROM Appointment a WHERE to_char(a.dateAppointment, 'DD-MM-YYYY') ilike :dateAppointment")
    List<Appointment> findByDateAppointment(String dateAppointment);

    /**
     * @param year - year of appointment (YYYY)
     * @return list of appointments
     */
    @Query("SELECT a FROM Appointment a WHERE to_char(a.dateAppointment, 'YYYY') ilike :year")
    List<Appointment> findByYear(String year);

    /**
     * @param time - time of appointment (HH:MM)
     * @return list of appointments
     */
    @Query("SELECT a FROM Appointment a WHERE to_char(a.dateAppointment, 'HH24:MI') ilike :time")
    List<Appointment> findByTime(String time);

    /**
     * @param location - location of appointment
     * @return list of appointments
     */
    List<Appointment> findByLocation(String location);

//    -- for doctor testing on search appointments --

    /**
     * @param name   - name of patient
     * @param doctor - doctor who is logged in
     * @return list of appointments
     */
    List<Appointment> findAllByPatientNameAndDoctor(String name, Doctor doctor);

    /**
     * @param surname - surname of patient
     * @param doctor  - doctor who is logged in
     * @return list of appointments
     */
    List<Appointment> findAllByPatientSurnameAndDoctor(String surname, Doctor doctor);

    /**
     * @param email  - email of patient
     * @param doctor - doctor who is logged in
     * @return list of appointments
     */
    List<Appointment> findAllByPatientEmailAndDoctor(String email, Doctor doctor);

    /**
     * @param name   - name of doctor
     * @param doctor - doctor who is logged in
     * @return list of appointments
     */
    List<Appointment> findAllByDoctorNameAndDoctor(String name, Doctor doctor);

    /**
     * @param surname - surname of doctor
     * @param doctor  - doctor who is logged in
     * @return list of appointments
     */
    List<Appointment> findAllByDoctorSurnameAndDoctor(String surname, Doctor doctor);

    /**
     * @param email  - email of doctor
     * @param doctor - doctor who is logged in
     * @return list of appointments
     */
    List<Appointment> findAllByDoctorEmailAndDoctor(String email, Doctor doctor);

    /**
     * @param name    - name of patient
     * @param surname - surname of patient
     * @param doctor  - doctor who is logged in
     * @return list of appointments
     */
    List<Appointment> findAllByPatientNameAndPatientSurnameAndDoctor(String name, String surname, Doctor doctor);

    /**
     * @param name    - name of doctor
     * @param surname - surname of doctor
     * @param doctor  - doctor who is logged in
     * @return list of appointments
     */
    List<Appointment> findAllByDoctorNameAndDoctorSurnameAndDoctor(String name, String surname, Doctor doctor);

    /**
     * @param dateAppointment - date of appointment (DD-MM-YYYY)
     * @param doctor          - doctor who is logged in
     * @return list of appointments
     */
    @Query("SELECT a FROM Appointment a WHERE to_char(a.dateAppointment, 'DD-MM-YYYY') ilike :dateAppointment AND a.doctor = :doctor")
    List<Appointment> findByDateAppointmentAndDoctor(String dateAppointment, Doctor doctor);

    /**
     * @param year   - year of appointment (YYYY)
     * @param doctor - doctor who is logged in
     * @return list of appointments
     */
    @Query("SELECT a FROM Appointment a WHERE to_char(a.dateAppointment, 'YYYY') ilike :year AND a.doctor = :doctor")
    List<Appointment> findByYearAndDoctor(String year, Doctor doctor);

    /**
     * @param time   - time of appointment (HH:MM)
     * @param doctor - doctor who is logged in
     * @return list of appointments
     */
    @Query("SELECT a FROM Appointment a WHERE to_char(a.dateAppointment, 'HH24:MI') ilike :time AND a.doctor = :doctor")
    List<Appointment> findByTimeAndDoctor(String time, Doctor doctor);

    /**
     * @param location - location of appointment
     * @param doctor   - doctor who is logged in
     * @return list of appointments
     */
    List<Appointment> findByLocationAndDoctor(String location, Doctor doctor);

    //    -- for patient testing on search appointments --

    /**
     * @param name    - name of patient
     * @param patient - patient who is logged in
     * @return list of appointments
     */
    List<Appointment> findAllByPatientNameAndPatient(String name, Patient patient);

    /**
     * @param surname - surname of patient
     * @param patient - patient who is logged in
     * @return list of appointments
     */
    List<Appointment> findAllByPatientSurnameAndPatient(String surname, Patient patient);

    /**
     * @param email   - email of patient
     * @param patient - patient who is logged in
     * @return list of appointments
     */
    List<Appointment> findAllByPatientEmailAndPatient(String email, Patient patient);

    /**
     * @param name    - name of doctor
     * @param patient - patient who is logged in
     * @return list of appointments
     */
    List<Appointment> findAllByDoctorNameAndPatient(String name, Patient patient);

    /**
     * @param surname - surname of doctor
     * @param patient - patient who is logged in
     * @return list of appointments
     */
    List<Appointment> findAllByDoctorSurnameAndPatient(String surname, Patient patient);

    /**
     * @param email   - email of doctor
     * @param patient - patient who is logged in
     * @return list of appointments
     */
    List<Appointment> findAllByDoctorEmailAndPatient(String email, Patient patient);

    /**
     * @param name    - name of doctor
     * @param surname - surname of doctor
     * @param patient - patient who is logged in
     * @return list of appointments
     */
    List<Appointment> findAllByPatientNameAndPatientSurnameAndPatient(String name, String surname, Patient patient);

    /**
     * @param name    - name of doctor
     * @param surname - surname of doctor
     * @param patient - patient who is logged in
     * @return list of appointments
     */
    List<Appointment> findAllByDoctorNameAndDoctorSurnameAndPatient(String name, String surname, Patient patient);

    /**
     * @param dateAppointment - date of appointment (DD-MM-YYYY)
     * @param patient         - patient who is logged in
     * @return list of appointments
     */
    @Query("SELECT a FROM Appointment a WHERE to_char(a.dateAppointment, 'DD-MM-YYYY') ilike :dateAppointment and a.patient = :patient")
    List<Appointment> findByDateAppointmentAndPatient(String dateAppointment, Patient patient);

    /**
     * @param year    - year of appointment (YYYY)
     * @param patient - patient who is logged in
     * @return list of appointments
     */
    @Query("SELECT a FROM Appointment a WHERE to_char(a.dateAppointment, 'YYYY') ilike :year and a.patient = :patient")
    List<Appointment> findByYearAndPatient(String year, Patient patient);

    /**
     * @param time    - time of appointment (HH:MM)
     * @param patient - patient who is logged in
     * @return list of appointments
     */
    @Query("SELECT a FROM Appointment a WHERE to_char(a.dateAppointment, 'HH24:MI') ilike :time and a.patient = :patient")
    List<Appointment> findByTimeAndPatient(String time, Patient patient);

    /**
     * @param location - location of appointment
     * @param patient  - patient who is logged in
     * @return list of appointments
     */
    List<Appointment> findByLocationAndPatient(String location, Patient patient);

    // -- for api rest controller testing

    /**
     * @param doctor - doctor who is logged in
     * @return list of appointments
     */
    List<Appointment> findAllAppointmentsByDoctor(Doctor doctor);

    /**
     * @param patient - patient who is logged in
     * @return list of appointments
     */
    List<Appointment> findAllAppointmentsByPatient(Patient patient);
}
