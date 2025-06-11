package be.kdg.prog5.hcs.controller;

import be.kdg.prog5.hcs.domain.Appointment;
import be.kdg.prog5.hcs.security.CustomUser;
import be.kdg.prog5.hcs.service.AppointmentService;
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
 * Controller for the appointment pages
 */
@Controller
@RequestMapping("appointments")
public class AppointmentController {
    private final Logger LOGGER = LoggerFactory.getLogger(AppointmentController.class);
    private final AppointmentService appointmentService;

    /**
     * @param appointmentService the service for appointments
     */
    public AppointmentController(final AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    /**
     *  Getter for the appointment page
     *
     * @param id the id of the appointment
     * @param userDetails the user details of the logged-in user
     * @return the appointment page
     */
    @GetMapping("{id}")
    @PreAuthorize("@authorizationService.canReadAppointment(principal, #id)")
    public ModelAndView getAppointmentPage(
            @PathVariable("id") final int id,
            @AuthenticationPrincipal final CustomUser userDetails) {
        this.LOGGER.info("Called appointment page with id {}", id);

        final Appointment appointment = this.appointmentService.getAppointmentById(
                id,
                userDetails.getRole(),
                userDetails.getDoctor_id(),
                userDetails.getPatient_id()
        );

        this.LOGGER.debug("appointment: {}", appointment);

        final ModelAndView model = new ModelAndView("appointment");
        model.addObject("appointment", appointment);

        return model;
    }

    /**
     * Getter for the appointments' page
     *
     * @return the appointments' page
     */
    @GetMapping
    @PreAuthorize("@authorizationService.canReadAllAppointments(principal)")
    public String getAppointmentsPage() {
        this.LOGGER.info("Called appointments page");
        return "all_appointments";
    }

    /**
     * Getter for the new appointment page
     *
     * @return the new appointment page
     */
    @GetMapping("new")
    @PreAuthorize("@authorizationService.canCreateAppointment(principal)")
    public String getNewAppointmentPage() {
        this.LOGGER.info("Called new appointment page");
        return "create_appointment";
    }

    /**
     * Getter for the edit appointment page
     *
     * @param id the id of the appointment
     * @return the edit appointment page
     */
    @GetMapping("edit/{id}")
    @PreAuthorize("@authorizationService.canUpdateAppointment(principal, #id)")
    public ModelAndView getEditAppointmentPage(@PathVariable("id") final int id) {
        this.LOGGER.info("Called edit appointment page with id {}", id);

        final ModelAndView model = new ModelAndView("update_appointment");
        model.addObject("appointment_id", id);
        return model;
    }
}
