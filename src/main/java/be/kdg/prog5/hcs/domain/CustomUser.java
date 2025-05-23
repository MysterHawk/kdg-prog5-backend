package be.kdg.prog5.hcs.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.Collection;

@Getter
public class CustomUser extends User {
    private final Integer id;
    private final Integer patient_id;
    private final Integer doctor_id;
    private final String role;

    public CustomUser(final Integer id,
                      final String username,
                      final String password,
                      final Collection<? extends GrantedAuthority> authorities,
                      final Integer patient_id,
                      final Integer doctor_id,
                      final String role) {
        super(username, password, authorities);
        this.id = id;
        this.patient_id = patient_id;
        this.doctor_id = doctor_id;
        this.role = role;
    }

    public boolean isAdmin() {
        return this.role.equals("ADMIN");
    }

    public boolean isDoctor() {return this.role.equals("DOCTOR");}

    public boolean isPatient() {return this.role.equals("PATIENT");}
}
