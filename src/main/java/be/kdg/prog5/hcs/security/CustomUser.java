package be.kdg.prog5.hcs.security;

import java.io.Serial;
import java.util.Collection;
import be.kdg.prog5.hcs.domain.enums.UserRole;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;

/**
 * Custom user class to store additional information in the authentication token.
 */
@Getter
@EqualsAndHashCode(callSuper = true, of = {"id", "patientId", "doctorId", "role"})
@SuppressWarnings("PMD.ShortVariable")
public class CustomUser extends User {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Identifier for the user.
     */
    private final Integer id;
    /**
     * Identifier for the patient, if the user is a patient.
     */
    private final Integer patientId;
    /**
     * Identifier for the doctor, if the user is a doctor.
     */
    private final Integer doctorId;
    /**
     * Role of the user in the system, e.g. "DOCTOR", "PATIENT", "ADMIN" or "GUEST"
     */
    private final UserRole role;

    /**
     * Constructor for creating a CustomUser instance.
     *
     * @param userId      the unique identifier for the user
     * @param username    the username of the user
     * @param password    the password of the user
     * @param authorities the authorities granted to the user
     * @param patId   the identifier for the patient, if applicable
     * @param docId    the identifier for the doctor, if applicable
     * @param userRole        the role of the user in the system
     */
    @SuppressWarnings("PMD.CommentSize")
    public CustomUser(final Integer userId,
                      final String username,
                      final String password,
                      final Collection<? extends GrantedAuthority> authorities,
                      final Integer patId,
                      final Integer docId,
                      final UserRole userRole) {
        super(username, password, authorities);
        this.id = userId;
        this.patientId = patId;
        this.doctorId = docId;
        this.role = userRole;
    }

    /**
     * Helper function to check if the user is a patient.
     *
     * @return true if the user is a patient
     */
    public boolean isPatient() {
        return this.role.isPatient();
    }

    /**
     * Helper function to check if the user is a doctor.
     *
     * @return true if the user is a doctor
     */
    public boolean isDoctor() {
        return this.role.isDoctor();
    }

    /**
     * Helper function to check if the user is an admin.
     *
     * @return true if the user is an admin
     */
    public boolean isAdmin() {
        return this.role.isAdmin();
    }
}
