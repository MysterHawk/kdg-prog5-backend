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

@Controller
public class RegisterController {
    private final Logger LOGGER = LoggerFactory.getLogger(RegisterController.class);
    private final UserService userService;

    public RegisterController(final UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public String registerNewUser(
            @Valid final NewUserViewModel userViewModel,
            final HttpServletRequest request) throws ServletException {
        this.LOGGER.info("Registering new user: {}", userViewModel.getUsername());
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

    @GetMapping("/register")
    public String showRegister() {
        return "register";
    }
}
