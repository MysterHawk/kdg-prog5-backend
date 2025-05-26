package be.kdg.prog5.hcs.controller;

import be.kdg.prog5.hcs.domain.Appointment;
import be.kdg.prog5.hcs.service.AppointmentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;


@Controller
@RequestMapping("appointments")
public class AppointmentController {
    private final Logger LOGGER = LoggerFactory.getLogger(AppointmentController.class);
    private final AppointmentService appointmentService;

    public AppointmentController(final AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @GetMapping("{id}")
    // the security checks to see if you can access the appointment are done in the service
    public ModelAndView getAppointmentPage(@PathVariable("id") final int id) {
        LOGGER.info("Called appointment page with id {}", id);

        final Appointment appointment = appointmentService.getAppointmentById(id);

        LOGGER.debug("appointment: {}", appointment);

        final ModelAndView model = new ModelAndView("appointment");
        model.addObject("appointment", appointment);

        return model;
    }

    @GetMapping
    // anyone can see all appointments, the service layer will decide what appointments to show
    public String getAppointmentsPage() {
        LOGGER.info("Called appointments page");
        return "all_appointments";
    }

    @GetMapping("new")
    // anyone can see the new appointment page, but only doctor and admin can add prescriptions
    public String getNewAppointmentPage() {
        LOGGER.info("Called new appointment page");
        return "create_appointment";
    }

    @GetMapping("edit/{id}")
    @PreAuthorize("hasRole('ROLE_DOCTOR') or hasRole('ROLE_ADMIN')")
    // anyone can see the edit appointment page, but only doctor and admin can edit prescriptions
    public ModelAndView getEditAppointmentPage(@PathVariable("id") final int id) {
        LOGGER.info("Called edit appointment page with id {}", id);

        final ModelAndView model = new ModelAndView("update_appointment");
        model.addObject("appointment_id", id);
        return model;
    }
}
