package be.kdg.prog5.hcs.controller;

import be.kdg.prog5.hcs.domain.Doctor;
import be.kdg.prog5.hcs.domain.Patient;
import be.kdg.prog5.hcs.security.CustomUser;
import be.kdg.prog5.hcs.service.AppointmentService;
import be.kdg.prog5.hcs.service.DoctorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

@Controller
@RequestMapping("/doctors")
public class DoctorController {
    private final Logger LOGGER = LoggerFactory.getLogger(DoctorController.class);
    private final DoctorService doctorService;
    private final AppointmentService appointmentService;

    public DoctorController(final DoctorService doctorService, final AppointmentService appointmentService) {
        this.doctorService = doctorService;
        this.appointmentService = appointmentService;
    }

    @GetMapping("{id}")
    // anyone can see the doctor page
    public ModelAndView getDoctorPage(@PathVariable final int id, @AuthenticationPrincipal CustomUser userDetails){
        LOGGER.info("Getting doctor page for doctor with id: {}", id);

        final Doctor doctor = doctorService.getDoctorById(id, userDetails.getRole());
        final List<Patient> patients = appointmentService.getAllPatientsForDoctor(doctor);

        LOGGER.debug("Doctor: {}", doctor);
        LOGGER.debug("Patients: {}", patients);

        final ModelAndView model = new ModelAndView("doctor");
        model.addObject("doctor", doctor);
        model.addObject("patients", patients);
        return model;
    }

    @GetMapping
    // anyone can see the doctors page
    public ModelAndView getAllDoctorsPage(@AuthenticationPrincipal CustomUser userDetails){
        LOGGER.info("Getting all doctors page");

        final List<Doctor> doctors = doctorService.getAllDoctors(userDetails.getRole(), userDetails.getDoctor_id());

        LOGGER.debug("Doctors: {}", doctors);

        final ModelAndView model = new ModelAndView("all_doctors");
        model.addObject("doctors", doctors);
        return model;
    }

    @GetMapping("/new")
    @PreAuthorize("@authorizationService.canCreateDoctor(principal)")
    public String getNewDoctorPage(){
        LOGGER.info("Getting new doctor page");
        return "create_doctor";
    }


    @RequestMapping("update")
    @PreAuthorize("@authorizationService.canUpdateProfileDoctor(principal)")
    public ModelAndView updateProfile(@AuthenticationPrincipal CustomUser userDetails) {
        final ModelAndView modelAndView = new ModelAndView("update_doctor");

        modelAndView.addObject("doctor_id", userDetails.getDoctor_id());

        return modelAndView;
    }

    @RequestMapping("edit/{id}")
    @PreAuthorize("@authorizationService.canAccessEditPageDoctor(principal, #id)")
    public ModelAndView editProfile(@PathVariable("id") Integer id) {
        final ModelAndView modelAndView = new ModelAndView("update_doctor");

        modelAndView.addObject("doctor_id", id);

        return modelAndView;
    }
}
