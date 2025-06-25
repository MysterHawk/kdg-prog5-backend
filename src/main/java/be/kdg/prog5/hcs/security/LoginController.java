package be.kdg.prog5.hcs.security;

import lombok.NoArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * LoginController manages the login page.
 */
@Controller
@NoArgsConstructor
public class LoginController {
    /**
     * Logger for the LoginController.
     */
    private final Logger logger = LoggerFactory.getLogger(LoginController.class);

    /**
     * Getter for the login page.
     *
     * @return the page name of the login page
     */
    @GetMapping("/login")
    public String showLogin() {
        this.logger.info("GET /login");
        return "login";
    }
}
