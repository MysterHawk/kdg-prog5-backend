package be.kdg.prog5.hcs.security;

import be.kdg.prog5.hcs.domain.enums.UserRole;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.Collection;

/**
 * Custom user class to store additional information in the authentication token
 */
@Getter
public class CustomUser extends User {
    private final Integer id;
    private final Integer patient_id;
    private final Integer doctor_id;
    private final UserRole role;

    /**
     * @param id - user id
     * @param username - username
     * @param password - password
     * @param authorities - authorities
     * @param patient_id - patient id
     * @param doctor_id - doctor id
     * @param role - role
     */
    public CustomUser(final Integer id,
                      final String username,
                      final String password,
                      final Collection<? extends GrantedAuthority> authorities,
                      final Integer patient_id,
                      final Integer doctor_id,
                      final UserRole role) {
        super(username, password, authorities);
        this.id = id;
        this.patient_id = patient_id;
        this.doctor_id = doctor_id;
        this.role = role;
    }

    /**
     * Helper function to check if the user is a patient
     *
     * @return true if the user is a patient
     */
    public boolean isPatient() {
        return this.role.isPatient();
    }

    /**
     * Helper function to check if the user is a doctor
     *
     * @return true if the user is a doctor
     */
    public boolean isDoctor() {
        return this.role.isDoctor();
    }

    /**
     * Helper function to check if the user is an admin
     *
     * @return true if the user is an admin
     */
    public boolean isAdmin() {
        return this.role.isAdmin();
    }
}
