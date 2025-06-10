package be.kdg.prog5.hcs.controller;

import be.kdg.prog5.hcs.domain.Doctor;
import be.kdg.prog5.hcs.domain.Patient;
import be.kdg.prog5.hcs.domain.enums.UserRole;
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
    public ModelAndView getDoctorPage(@PathVariable final int id, @AuthenticationPrincipal final CustomUser userDetails){
        this.LOGGER.info("Getting doctor page for doctor with id: {}", id);

        final Doctor doctor = this.doctorService.getDoctorById(id, userDetails.getRole());
        final List<Patient> patients = this.appointmentService.getAllPatientsForDoctor(doctor);

        this.LOGGER.debug("Doctor: {}", doctor);
        this.LOGGER.debug("Patients: {}", patients);

        final ModelAndView model = new ModelAndView("doctor");
        model.addObject("doctor", doctor);
        model.addObject("patients", patients);
        return model;
    }

    @GetMapping
    // anyone can see the doctors page
    public ModelAndView getAllDoctorsPage(@AuthenticationPrincipal final CustomUser userDetails){
        this.LOGGER.info("Getting all doctors page");

        final UserRole role;
        final Integer doctorId;

        if (userDetails == null) {
            role = UserRole.GUEST;
            doctorId = null;
        } else {
            role = userDetails.getRole();
            doctorId = userDetails.getDoctor_id();
        }

        final List<Doctor> doctors = this.doctorService.getAllDoctors(role, doctorId);

        this.LOGGER.debug("Doctors: {}", doctors);

        final ModelAndView model = new ModelAndView("all_doctors");
        model.addObject("doctors", doctors);
        return model;
    }

    @GetMapping("/new")
    @PreAuthorize("@authorizationService.canCreateDoctor(principal)")
    public String getNewDoctorPage(){
        this.LOGGER.info("Getting new doctor page");
        return "create_doctor";
    }


    @RequestMapping("update")
    @PreAuthorize("@authorizationService.canUpdateProfileDoctor(principal)")
    public ModelAndView updateProfile(@AuthenticationPrincipal final CustomUser userDetails) {
        final ModelAndView modelAndView = new ModelAndView("update_doctor");

        modelAndView.addObject("doctor_id", userDetails.getDoctor_id());

        return modelAndView;
    }

    @RequestMapping("edit/{id}")
    @PreAuthorize("@authorizationService.canAccessEditPageDoctor(principal, #id)")
    public ModelAndView editProfile(@PathVariable("id") final Integer id) {
        final ModelAndView modelAndView = new ModelAndView("update_doctor");

        modelAndView.addObject("doctor_id", id);

        return modelAndView;
    }
}
