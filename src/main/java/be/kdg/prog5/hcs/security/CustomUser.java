package be.kdg.prog5.hcs.security;

import be.kdg.prog5.hcs.domain.enums.UserRole;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.Collection;

@Getter
public class CustomUser extends User {
    private final Integer id;
    private final Integer patient_id;
    private final Integer doctor_id;
    private final UserRole role;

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

    // helper functions to make life easier in the authentication service
    public boolean isPatient() {
        return this.role.isPatient();
    }

    public boolean isDoctor() {
        return this.role.isDoctor();
    }

    public boolean isAdmin() {
        return this.role.isAdmin();
    }
}
