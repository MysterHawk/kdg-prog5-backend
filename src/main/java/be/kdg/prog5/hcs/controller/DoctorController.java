package be.kdg.prog5.hcs.controller;

import be.kdg.prog5.hcs.domain.Doctor;
import be.kdg.prog5.hcs.service.DoctorService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

@Controller
@RequestMapping("/doctors")
public class DoctorController {

    private final DoctorService doctorService;

    public DoctorController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    @GetMapping
    public ModelAndView getAllDoctorsPage(){
        final List<Doctor> doctors = doctorService.getAllDoctors();
        final ModelAndView model = new ModelAndView("all_doctors");
        model.addObject("doctors", doctors);
        return model;
    }
}
