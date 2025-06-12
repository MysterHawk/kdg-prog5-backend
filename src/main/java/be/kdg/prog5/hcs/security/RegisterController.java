package be.kdg.prog5.hcs.security;

import be.kdg.prog5.hcs.controller.viewmodel.NewUserViewModel;
import be.kdg.prog5.hcs.domain.enums.Gender;
import be.kdg.prog5.hcs.domain.enums.UserRole;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import java.time.LocalDate;

/**
 * Controller for the registration of new users.
 */
@Controller
public class RegisterController {
    private final Logger logger = LoggerFactory.getLogger(RegisterController.class);
    private final UserService userService;

    /**
     * @param userService the user service to use
     */
    public RegisterController(final UserService userService) {
        this.userService = userService;
    }

    /**
     * Post mapping for the registration of new users.
     *
     * @param userViewModel the user view model to use
     * @param request       - the request to use
     * @return the redirect to the home page
     * @throws ServletException - if the user could not be registered
     */
    @PostMapping("/register")
    public String registerNewUser(
            @Valid final NewUserViewModel userViewModel,
            final HttpServletRequest request) throws ServletException {
        this.logger.info("Registering new user: {}", userViewModel.getUsername());
        this.userService.createNewUser(
                userViewModel.getUsername(),
                userViewModel.getPassword(),
                userViewModel.getEmail(),
                userViewModel.getName(),
                userViewModel.getSurname(),
                Gender.fromValue(userViewModel.getGender()),
                LocalDate.parse(userViewModel.getBirthDate()),
                UserRole.PATIENT);

        request.login(
                userViewModel.getUsername(),
                userViewModel.getPassword());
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
