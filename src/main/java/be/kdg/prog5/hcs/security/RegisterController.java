package be.kdg.prog5.hcs.security;

import be.kdg.prog5.hcs.webapi.dto.NewUserDto;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class RegisterController {
    private final Logger LOGGER = LoggerFactory.getLogger(RegisterController.class);
    private final UserDetailsServiceImpl userService;

    public RegisterController(final UserDetailsServiceImpl userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public String registerNewUser(
            @Valid final NewUserDto userViewModel,
            final HttpServletRequest request) throws ServletException {
        LOGGER.info("Registering new user: {}", userViewModel.getUsername());
        userService.createNewUser(
                userViewModel.getUsername(),
                userViewModel.getPassword(),
                userViewModel.getEmail());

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
