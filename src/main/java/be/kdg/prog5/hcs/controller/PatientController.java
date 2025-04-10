package be.kdg.prog5.hcs.controller;

import be.kdg.prog5.hcs.domain.Patient;
import be.kdg.prog5.hcs.service.PatientService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

@Controller
@RequestMapping("/patients")
public class PatientController {

    private final PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    @GetMapping
    public ModelAndView getAllPatientsPage(){
        final List<Patient> patients = patientService.getAllPatients();
        final ModelAndView model = new ModelAndView("all_patients");
        model.addObject("patients", patients);
        return model;
    }
}
