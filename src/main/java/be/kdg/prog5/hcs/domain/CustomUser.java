package be.kdg.prog5.hcs.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.Collection;

@Getter
public class CustomUser extends User {
    private final int patient_id;
    private final int doctor_id;
    private final String role;

    public CustomUser(String username,
                      String password,
                      Collection<? extends GrantedAuthority> authorities,
                      int patient_id,
                      int doctor_id,
                      String role) {
        super(username, password, authorities);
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
