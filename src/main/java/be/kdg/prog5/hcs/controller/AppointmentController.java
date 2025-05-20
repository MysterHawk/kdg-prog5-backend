package be.kdg.prog5.hcs.controller;

import be.kdg.prog5.hcs.domain.Appointment;
import be.kdg.prog5.hcs.domain.Prescription;
import be.kdg.prog5.hcs.service.AppointmentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

@Controller
@RequestMapping("appointments")
public class AppointmentController {
    private final Logger LOGGER = LoggerFactory.getLogger(AppointmentController.class);
    private final AppointmentService appointmentService;
    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }


    @GetMapping("{id}")
    public ModelAndView getAppointmentPage(@PathVariable("id") int id) {
        LOGGER.info("Called appointment page with id {}", id);

        final Appointment appointment = appointmentService.getAppointmentById(id);

        LOGGER.debug("appointment: {}", appointment);

        final ModelAndView model = new ModelAndView("appointment");
        model.addObject("appointment", appointment);

        return model;
    }

    @GetMapping
    public String getAppointmentsPage() {
        LOGGER.info("Called appointments page");
        return "all_appointments";
    }

    @GetMapping("new")
    public String getNewAppointmentPage() {
        LOGGER.info("Called new appointment page");
        return "create_appointment";
    }
}
