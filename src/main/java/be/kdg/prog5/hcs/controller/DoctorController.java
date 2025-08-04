package be.kdg.prog5.hcs.controller;

import java.util.List;
import be.kdg.prog5.hcs.domain.Doctor;
import be.kdg.prog5.hcs.domain.Patient;
import be.kdg.prog5.hcs.domain.enums.UserRole;
import be.kdg.prog5.hcs.security.CustomUser;
import be.kdg.prog5.hcs.service.AppointmentService;
import be.kdg.prog5.hcs.service.DoctorService;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

/**
 * Controller for the doctor pages.
 */
@Controller
@AllArgsConstructor
@RequestMapping("/doctors")
public class DoctorController {
    /**
     * Logger for the DoctorController.
     */
    private final Logger logger = LoggerFactory.getLogger(DoctorController.class);
    /**
     * Service for handling doctors and their appointments.
     */
    private final DoctorService docService;
    /**
     * Service for handling appointments related to doctors.
     */
    private final AppointmentService appService;

    /**
     * Getter for the doctor page.
     *
     * @param docId       the id of the doctor
     * @param userDetails the user details of the logged in user
     * @return the doctor page
     */
    @GetMapping("{id}")
    // anyone can see the doctor page
    public ModelAndView getDoctorPage(@PathVariable("id") final int docId, @AuthenticationPrincipal final CustomUser userDetails) {
        this.logger.info("Getting doctor page for doctor with id: {}", docId);

        final Doctor doctor = this.docService.getDoctorEntityById(docId, userDetails.getRole());
        final List<Patient> patients = this.appService.getAllPatientsForDoctor(doctor);

        this.logger.debug("Doctor: {}", doctor);
        this.logger.debug("Patients: {}", patients);

        final ModelAndView model = new ModelAndView("doctor");
        model.addObject("doctor", doctor);
        model.addObject("patients", patients);
        return model;
    }

    /**
     * Getter for the doctor's page.
     *
     * @param userDetails the user details of the logged in user
     * @return the doctor's page
     */
    @GetMapping
    // anyone can see the doctors page
    public ModelAndView getAllDoctorsPage(@AuthenticationPrincipal final CustomUser userDetails) {
        this.logger.info("Getting all doctors page");

        final UserRole role;
        final Integer doctorId;

        if (userDetails == null) {
            role = UserRole.GUEST;
            doctorId = null;
        } else {
            role = userDetails.getRole();
            doctorId = userDetails.getDoctorId();
        }

        final List<Doctor> doctors = this.docService.getAllDoctorsEntities(role, doctorId);

        this.logger.debug("Doctors: {}", doctors);

        final ModelAndView model = new ModelAndView("all_doctors");
        model.addObject("doctors", doctors);
        return model;
    }

    /**
     * Getter for the new doctor page.
     *
     * @return the new doctor page
     */
    @GetMapping("/new")
    @PreAuthorize("@authorizationService.canCreateDoctor(principal)")
    public String getNewDoctorPage() {
        this.logger.info("Getting new doctor page");
        return "create_doctor";
    }


    /**
     * Getter for the update doctor page.
     *
     * @param userDetails the user details of the logged in user
     * @return the update doctor page
     */
    @RequestMapping("update")
    @PreAuthorize("@authorizationService.canUpdateProfileDoctor(principal)")
    public ModelAndView updateProfile(@AuthenticationPrincipal final CustomUser userDetails) {
        final ModelAndView modelAndView = new ModelAndView("update_doctor");

        modelAndView.addObject("doctor_id", userDetails.getDoctorId());

        return modelAndView;
    }

    /**
     * Getter for the update doctor page.
     *
     * @param docId the id of the doctor to edit
     * @return the update doctor page
     */
    @RequestMapping("edit/{id}")
    @PreAuthorize("@authorizationService.canAccessEditPageDoctor(principal, #docId)")
    public ModelAndView editProfile(@PathVariable("id") final Integer docId) {
        final ModelAndView modelAndView = new ModelAndView("update_doctor");

        modelAndView.addObject("doctor_id", docId);

        return modelAndView;
    }
}
