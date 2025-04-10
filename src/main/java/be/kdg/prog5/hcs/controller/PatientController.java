package be.kdg.prog5.hcs.controller;

import be.kdg.prog5.hcs.domain.Appointment;
import be.kdg.prog5.hcs.domain.Doctor;
import be.kdg.prog5.hcs.domain.Patient;
import be.kdg.prog5.hcs.dto.PatientDto;
import be.kdg.prog5.hcs.service.AppointmentService;
import be.kdg.prog5.hcs.service.PatientService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

@Controller
@RequestMapping("/patients")
public class PatientController {

    private final PatientService patientService;
    private final AppointmentService appointmentService;

    public PatientController(PatientService patientService, AppointmentService appointmentService) {
        this.patientService = patientService;
        this.appointmentService = appointmentService;
    }

    @GetMapping("{id}")
    public ModelAndView getPatientPage(@PathVariable int id){
        final Patient patient = patientService.getPatientById(id);
        final List<Appointment> appointments = appointmentService.getAllAppointmentForPatient(patient);
        final ModelAndView model = new ModelAndView("patient");
        model.addObject("patient", patient);
        model.addObject("appointments", appointments);
        return model;
    }

    @GetMapping
    public ModelAndView getAllPatientsPage(){
        final List<Patient> patients = patientService.getAllPatients();
        final ModelAndView model = new ModelAndView("all_patients");
        model.addObject("patients", patients);
        return model;
    }

    @GetMapping("/new")
    public ModelAndView showCreatePatientForm() {
        ModelAndView modelAndView = new ModelAndView("create_patient");
        modelAndView.addObject("patient", new Patient());
        return modelAndView;
    }

    @PostMapping
    public String createPatient(@ModelAttribute PatientDto patient) {
        patientService.savePatient(patient);
        return "redirect:/patients"; // or wherever you want after saving
    }
}
