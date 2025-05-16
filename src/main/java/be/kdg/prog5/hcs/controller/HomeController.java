package be.kdg.prog5.hcs.controller;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.view.RedirectView;

@Controller
@RequestMapping("/")
public class HomeController {
    private final Logger LOGGER = LoggerFactory.getLogger(HomeController.class);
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

}

