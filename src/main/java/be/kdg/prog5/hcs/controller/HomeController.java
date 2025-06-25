package be.kdg.prog5.hcs.controller;


import lombok.NoArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Controller for the home page of the application.
 */
@Controller
@NoArgsConstructor
@RequestMapping("/")
public class HomeController {
    /**
     * Logger for the HomeController.
     */
    private final Logger logger = LoggerFactory.getLogger(HomeController.class);

    /**
     * Getter for the home page.
     *
     * @return the name of the view to render for the home page
     */
    // Method to handle the root URL ("/")
    @GetMapping
    public String index() {
        this.logger.info("Homepage requested");
        return "index";
    }
}

