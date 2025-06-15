package be.kdg.prog5.hcs.helpers;

import be.kdg.prog5.hcs.domain.Doctor;
import be.kdg.prog5.hcs.domain.Patient;
import be.kdg.prog5.hcs.domain.User;
import be.kdg.prog5.hcs.domain.enums.UserRole;
import be.kdg.prog5.hcs.domain.exception.NotFoundException;
import be.kdg.prog5.hcs.repository.UserRepository;
import be.kdg.prog5.hcs.security.CustomUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

/**
 * Helper class for security-related operations.
 */
@Component
@SuppressWarnings("PMD.AtLeastOneConstructor")
public class SecurityHelper {
    /**
     * Repository for managing user authentication data
     */
    @Autowired
    private UserRepository userRepo;

    /**
     * Helper method to get logged-in user from security context holder
     *
     * @return logged in user
     */
    public CustomUser getLoggedInUser() {
        final SecurityContext context = SecurityContextHolder.getContext();
        final Authentication authentication = context.getAuthentication();
        return extractPrincipal(authentication);
    }

    private CustomUser extractPrincipal(final Authentication authentication) {
        return (CustomUser) authentication.getPrincipal();
    }

    private UserRole getUserRole(final User user) {
        return user.getRole();
    }

    private Doctor getDoctorFromUser(final User user) {
        return user.getDoctor();
    }

    private Patient getPatientFromUser(final User user) {
        return user.getPatient();
    }

    /**
     * @return the role of the logged-in user
     */
    public UserRole getUserRole() {
        return getLoggedInUser().getRole();
    }

    /**
     * @return the ID of the logged-in user
     */
    public Integer getUserDoctorId() {
        return getLoggedInUser().getDoctorId();
    }

    /**
     * @return the ID of the logged-in user
     */
    public Integer getUserPatientId() {
        return getLoggedInUser().getPatientId();
    }

    /**
     * Helper method to get logged-in user from email and role
     *
     * @param email email of user
     * @param role  role of user
     * @return logged in user
     */
    public CustomUser getLoggedInUser(final String email, final UserRole role) {
        final User user;

        if (role.isPatient()) {
            user = this.userRepo.findByPatientEmail(email).orElseThrow(
                    () -> NotFoundException.forPatient(email)
            );
        } else if (role.isDoctor()) {
            user = this.userRepo.findByDoctorEmail(email).orElseThrow(
                    () -> NotFoundException.forDoctor(email)
            );
        } else {
            throw new IllegalArgumentException("Admin/other role is not supported");
        }

        return this.createCustomUser(user);
    }

    /**
     * Retrieves the logged-in user by username.
     *
     * @param username the username of the user
     * @return the logged-in user with the specified username
     */
    public CustomUser getLoggedInUser(final String username) {
        final User user = this.userRepo.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("No user found with username: " + username));

        return this.createCustomUser(user);
    }

    /**
     * Creates a CustomUser object from a User object.
     *
     * @param user the user to create a CustomUser from
     * @return a CustomUser object based on the provided User
     */
    private CustomUser createCustomUser(final User user) {
        final Set<GrantedAuthority> authorities = new HashSet<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_" + getUserRole(user).name()));

        final Integer doctorId = (getDoctorFromUser(user) != null) ? getDoctorFromUser(user).getId() : null;
        final Integer patientId = (getPatientFromUser(user) != null) ? getPatientFromUser(user).getId() : null;

        return new CustomUser(
                user.getId(),
                user.getUsername(),
                user.getPassword(),
                authorities,
                patientId,
                doctorId,
                user.getRole()
        );
    }
}
