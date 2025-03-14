package be.kdg.prog5.hcs.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/doctors")
public class DoctorsController {
    @GetMapping
    public String getDoctorsPage(){
        return "doctors";
    }
}
