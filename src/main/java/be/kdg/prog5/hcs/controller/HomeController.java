package be.kdg.prog5.hcs.controller;


import be.kdg.prog5.hcs.dto.NewUserDto;
import be.kdg.prog5.hcs.service.UserDetailsServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.view.RedirectView;

@Controller
@RequestMapping("/")
public class HomeController {
    private final Logger LOGGER = LoggerFactory.getLogger(HomeController.class);
    private final UserDetailsServiceImpl userService;

    public HomeController(final UserDetailsServiceImpl userService) {
        this.userService = userService;
    }

    // Method to handle the root URL ("/")
    @GetMapping
    public String index() {
        LOGGER.info("Homepage requested");
        return "index";
    }

    @GetMapping("/login")
    public String showLogin() {
        return "login";
    }

    @PostMapping("/register")
    public String registerNewUser(
            @Valid final NewUserDto userViewModel,
            final HttpServletRequest request) throws ServletException {
        userService.createNewUser(
                userViewModel.getUsername(),
                userViewModel.getPassword());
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

