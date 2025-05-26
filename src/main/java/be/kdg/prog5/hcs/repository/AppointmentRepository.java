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

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Integer> {
    @Query("select a.patient from Appointment a where a.doctor = ?1")
    List<Patient> findAllByDoctor(Doctor doctor);
    List<Appointment> findAllByPatient(Patient patient);
    @Query("select a from Appointment a join fetch a.prescriptions p where a = ?1")
    Appointment findById(Appointment appointment);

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
    List<Appointment> searchAppointments(@Param("searchTerm") String searchTerm,
                                         @Param("patientId") Integer patientId,
                                         @Param("doctorId") Integer doctorId);

    default List<Appointment> searchAllAppointmentsForPatient(String searchTerm, Integer patientId) {
        return searchAppointments(searchTerm, patientId, null);
    }

    default List<Appointment> searchAllAppointmentsForDoctor(String searchTerm, Integer doctorId) {
        return searchAppointments(searchTerm, null, doctorId);
    }

    default List<Appointment> searchAllAppointments(String searchTerm) {
        return searchAppointments(searchTerm, null, null);
    }

    Optional<Appointment> findByDoctorAndPatientAndDateAppointmentAndLocation(
            Doctor doctor,
            Patient patient,
            LocalDateTime dateAppointment,
            String location
    );

    Optional<Appointment> findByIdAndPatientId(Integer appointmentId, Integer patientId);

    Optional<Appointment> findByIdAndDoctorId(Integer appointmentId, Integer doctorId);
}
