package be.kdg.prog5.hcs.security;

import be.kdg.prog5.hcs.domain.User;
import be.kdg.prog5.hcs.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

/**
 * This class is used by spring security to authenticate and authorize users.
 */
@Service
@AllArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {
    /**
     * Logger for logging user details service operations.
     */
    private final Logger logger = LoggerFactory.getLogger(UserDetailsServiceImpl.class);
    /**
     * The user repository used to retrieve user data from the database.
     */
    private final UserRepository userRepository;

    /**
     * Logins a user and returns a fully populated user record.
     *
     * @param username the username identifying the user whose data is required.
     * @return a fully populated user record
     * @throws UsernameNotFoundException if the user could not be found
     */
    @Override
    public UserDetails loadUserByUsername(final String username) {
        this.logger.info("Loading user by username: {}", username);

        final User user = this.userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("No user found with username: " + username));

        final Set<GrantedAuthority> authorities = new HashSet<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));

        final Integer doctorId = (user.getDoctor() != null) ? user.getDoctor().getId() : null;
        final Integer patientId = (user.getPatient() != null) ? user.getPatient().getId() : null;

        this.logger.info("User found: {}", user);
        this.logger.info("Authorities: {}", authorities);
        this.logger.info("Doctor ID: {}", doctorId);
        this.logger.info("Patient ID: {}", patientId);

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

