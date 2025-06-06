package be.kdg.prog5.hcs.controller;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/")
public class HomeController {
    private final Logger LOGGER = LoggerFactory.getLogger(HomeController.class);

    // Method to handle the root URL ("/")
    @GetMapping
    public String index() {
        this.LOGGER.info("Homepage requested");
        return "index";
    }
}

