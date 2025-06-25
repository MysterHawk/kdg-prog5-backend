package be.kdg.prog5.hcs.domain;

import be.kdg.prog5.hcs.domain.enums.UserRole;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * This class represents a logged-in user in the system.
 * It is used to authenticate and authorize users.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "application_user")
@SuppressWarnings({"PMD.ShortVariable", "PMD.ShortClassName"})
public class User {
    /**
     * The unique identifier for the user.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * The username of the user.
     */
    @Column(nullable = false, unique = true)
    private String username;

    /**
     * The password of the user.
     */
    @Column(nullable = false)
    private String password;

    /**
     * The role of the user in the system.
     */
    @Enumerated(EnumType.STRING)
    private UserRole role; // e.g. "DOCTOR", "PATIENT", "ADMIN", "GUEST

    /**
     * The doctor associated with the user.
     */
    @OneToOne
    @JoinColumn(name = "doctor_id")
    private Doctor doctor;

    /**
     * The patient associated with the user.
     */
    @OneToOne
    @JoinColumn(name = "patient_id")
    private Patient patient;
}

