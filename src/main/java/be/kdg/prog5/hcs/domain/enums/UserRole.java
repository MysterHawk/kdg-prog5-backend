package be.kdg.prog5.hcs.domain.enums;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Collection;
import java.util.List;

public enum UserRole {
    ADMIN, DOCTOR, PATIENT, GUEST;

    public boolean isAdmin() {
        return this == ADMIN;
    }

    public boolean isDoctor() {
        return this == DOCTOR;
    }

    public boolean isPatient() {
        return this == PATIENT;
    }

    public boolean isGuest() {
        return this == GUEST;
    }
}
