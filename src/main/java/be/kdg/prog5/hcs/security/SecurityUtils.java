package be.kdg.prog5.hcs.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.nio.file.AccessDeniedException;
import java.util.Optional;

@Component
public class SecurityUtils {

    private static final Logger LOGGER = LoggerFactory.getLogger(SecurityUtils.class);

    public static Optional<CustomUser> getCurrentUser() {
        LOGGER.info("Getting current authenticated user (optional)");

        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

            if (authentication == null || !authentication.isAuthenticated()) {
                return Optional.empty();
            }

            Object principal = authentication.getPrincipal();

            if (principal instanceof CustomUser userDetails) {
                LOGGER.info("User details found: {}", userDetails.getUsername());
                return Optional.of(userDetails);
            }

            return Optional.empty();
        } catch (Exception e) {
            LOGGER.warn("Error getting current user: {}", e.getMessage());
            return Optional.empty();
        }
    }
}
