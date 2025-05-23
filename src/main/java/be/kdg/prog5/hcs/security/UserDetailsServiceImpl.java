package be.kdg.prog5.hcs.security;

import be.kdg.prog5.hcs.domain.*;
import be.kdg.prog5.hcs.domain.enums.UserRole;
import be.kdg.prog5.hcs.domain.exception.ConflictException;
import be.kdg.prog5.hcs.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private PasswordEncoder passwordEncoder;

    private final UserRepository userRepository;

    private final Logger LOGGER = LoggerFactory.getLogger(UserDetailsServiceImpl.class);

    public UserDetailsServiceImpl(final UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(final String username) throws UsernameNotFoundException {
        LOGGER.info("Loading user by username: {}", username);

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("No user found with username: " + username));

        Set<GrantedAuthority> authorities = new HashSet<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));

        Integer doctorId = (user.getDoctor() != null) ? user.getDoctor().getId() : null;
        Integer patientId = (user.getPatient() != null) ? user.getPatient().getId() : null;

        LOGGER.info("User found: {}", user);
        LOGGER.info("Authorities: {}", authorities);
        LOGGER.info("Doctor ID: {}", doctorId);
        LOGGER.info("Patient ID: {}", patientId);

        return new CustomUser(
                user.getId(),
                user.getUsername(),
                user.getPassword(),
                authorities,
                patientId,
                doctorId,
                user.getRole().toString()
        );
    }

    public void createNewUser(final String username, final String password) throws ConflictException {
        LOGGER.info("Creating new user with username: {}", username);

        // Check if the username already exists in case throws an exception
        if (userRepository.findByUsername(username).isPresent()) {
            LOGGER.error("Username already exists: {}", username);
            throw ConflictException.forUser(username);
        }

        userRepository.save(new User(null, username, passwordEncoder.encode(password), UserRole.PATIENT, null, null));
    }

    public CustomUser getLoggedInUser() throws AccessDeniedException {
        LOGGER.info("Getting logged in user");

        // stuff to get userDetails from the security context
        final Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        final Object principal = authentication.getPrincipal();

        // extract user details from the principal
        if (principal instanceof final CustomUser userDetails) {
            LOGGER.info("User details found: {}", userDetails);
            return userDetails;
        }
        else{
            throw new AccessDeniedException("User not authenticated");
        }
    }

    public void deleteDoctor(final Doctor doctor){
        LOGGER.info("Deleting doctor with ID from user repository: {}", doctor.getId());
        // I don't check for exceptions if not found because some doctors might not have an account
        userRepository.findByDoctorId(doctor.getId()).ifPresent(userRepository::delete);
    }

    public void deletePatient(final Patient patient){
        LOGGER.info("Deleting patient with ID from user repository: {}", patient.getId());
        // I don't check for exceptions if not found because some patients might not have an account
        userRepository.findByPatientId(patient.getId()).ifPresent(userRepository::delete);
    }
}

