package be.kdg.prog5.hcs.security;

import be.kdg.prog5.hcs.controller.HomeController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 *  LoginController manages the login page
 */
@Controller
public class LoginController {
    private final Logger LOGGER = LoggerFactory.getLogger(LoginController.class);

    /**
     * Getter for the login page
     *
     * @return the page name of the login page
     */
    @GetMapping("/login")
    public String showLogin() {
        this.LOGGER.info("GET /login");
        return "login";
    }
}
