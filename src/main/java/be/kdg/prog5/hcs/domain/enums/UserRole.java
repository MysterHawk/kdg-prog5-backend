package be.kdg.prog5.hcs.domain.enums;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Collection;
import java.util.List;

public enum UserRole {
    ADMIN, DOCTOR, PATIENT;

    public Collection<? extends GrantedAuthority> getAuthorities() {
        return switch (this) {
            case ADMIN -> List.of(new SimpleGrantedAuthority("ROLE_ADMIN"));
            case DOCTOR -> List.of(new SimpleGrantedAuthority("ROLE_DOCTOR"));
            case PATIENT -> List.of(new SimpleGrantedAuthority("ROLE_PATIENT"));
        };
    }

    public boolean isAdmin() {
        return this == ADMIN;
    }

    public boolean isDoctor() {
        return this == DOCTOR;
    }

    public boolean isPatient() {
        return this == PATIENT;
    }
}
