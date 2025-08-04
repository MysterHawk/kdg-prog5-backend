package be.kdg.prog5.hcs.controller;

import be.kdg.prog5.hcs.domain.Appointment;
import be.kdg.prog5.hcs.security.CustomUser;
import be.kdg.prog5.hcs.service.AppointmentService;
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
 * Controller for the appointment pages.
 */
@Controller
@AllArgsConstructor
@RequestMapping("appointments")
public class AppointmentController {
    /**
     * Logger for the AppointmentController.
     */
    private final Logger logger = LoggerFactory.getLogger(AppointmentController.class);
    /**
     * Service for handling appointments.
     */
    private final AppointmentService appService;

    /**
     * Getter for the appointment page.
     *
     * @param appId       the id of the appointment
     * @param userDetails the user details of the logged-in user
     * @return the appointment page
     */
    @GetMapping("{id}")
    @PreAuthorize("@authorizationService.canReadAppointment(principal, #appId)")
    public ModelAndView getAppointmentPage(
            @PathVariable("id") final int appId,
            @AuthenticationPrincipal final CustomUser userDetails) {
        this.logger.info("Called appointment page with id {}", appId);

        final Appointment appointment = this.appService.getAppointmentEntityById(
                appId,
                userDetails.getRole(),
                userDetails.getDoctorId(),
                userDetails.getPatientId()
        );

        this.logger.debug("appointment: {}", appointment);

        final ModelAndView model = new ModelAndView("appointment");
        model.addObject("appointment", appointment);

        return model;
    }

    /**
     * Getter for the appointments' page.
     *
     * @return the appointments' page
     */
    @GetMapping
    @PreAuthorize("@authorizationService.canReadAllAppointments(principal)")
    public String getAppointmentsPage() {
        this.logger.info("Called appointments page");
        return "all_appointments";
    }

    /**
     * Getter for the new appointment page.
     *
     * @return the new appointment page
     */
    @GetMapping("new")
    @PreAuthorize("@authorizationService.canCreateAppointment(principal)")
    public String getNewAppointmentPage() {
        this.logger.info("Called new appointment page");
        return "create_appointment";
    }

    /**
     * Getter for the edit appointment page.
     *
     * @param appId the id of the appointment
     * @return the edit appointment page
     */
    @GetMapping("edit/{id}")
    @PreAuthorize("@authorizationService.canUpdateAppointment(principal, #appId)")
    public ModelAndView getEditAppointmentPage(@PathVariable("id") final int appId) {
        this.logger.info("Called edit appointment page with id {}", appId);

        final ModelAndView model = new ModelAndView("update_appointment");
        model.addObject("appointment_id", appId);
        return model;
    }
}
