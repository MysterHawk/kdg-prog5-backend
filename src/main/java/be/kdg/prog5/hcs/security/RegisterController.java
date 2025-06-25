package be.kdg.prog5.hcs.security;

import be.kdg.prog5.hcs.controller.viewmodel.NewUserViewModel;
import be.kdg.prog5.hcs.domain.enums.UserRole;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * Controller for the registration of new users.
 */
@Controller
@AllArgsConstructor
public class RegisterController {
    /**
     * Logger for the RegisterController.
     */
    private final Logger logger = LoggerFactory.getLogger(RegisterController.class);
    /**
     * Service for handling user registration and management.
     */
    private final UserService userService;

    /**
     * Post mapping for the registration of new users.
     *
     * @param newUser the user view model to use
     * @param request - the request to use
     * @return the redirect to the home page
     * @throws ServletException - if the user could not be registered
     */
    @PostMapping("/register")
    public String registerNewUser(
            @Valid final NewUserViewModel newUser,
            final HttpServletRequest request) throws ServletException {
        this.logger.info("Registering new user: {}", newUser.getUsername());
        this.userService.createNewUser(newUser, UserRole.PATIENT);

        request.login(
                newUser.getUsername(),
                newUser.getPassword());
        return "redirect:/";
    }

    /**
     * Getter for the register page.
     *
     * @return the register page
     */
    @GetMapping("/register")
    public String showRegister() {
        return "register";
    }
}
