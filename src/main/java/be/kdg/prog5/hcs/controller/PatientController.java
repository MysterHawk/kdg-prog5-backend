package be.kdg.prog5.hcs.controller;

import be.kdg.prog5.hcs.domain.Appointment;
import be.kdg.prog5.hcs.domain.Patient;
import be.kdg.prog5.hcs.security.CustomUser;
import be.kdg.prog5.hcs.webapi.dto.PatientDto;
import be.kdg.prog5.hcs.webapi.dto.mapper.PatientMapper;
import be.kdg.prog5.hcs.service.AppointmentService;
import be.kdg.prog5.hcs.service.PatientService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

@Controller
@RequestMapping("/patients")
public class PatientController {
    private final Logger LOGGER = LoggerFactory.getLogger(PatientController.class);
    private final PatientService patientService;
    private final AppointmentService appointmentService;
    private final PatientMapper patientMapper;

    public PatientController(final PatientService patientService, final AppointmentService appointmentService, final PatientMapper patientMapper) {
        this.patientService = patientService;
        this.appointmentService = appointmentService;
        this.patientMapper = patientMapper;
    }

    @GetMapping("{id}")
    @PreAuthorize("@authorizationService.canReadPatient(principal, #id)")
    public ModelAndView getPatientPage(
            @PathVariable final int id,
            @AuthenticationPrincipal final CustomUser userDetails
    ) {
        LOGGER.info("Getting patient page for patient with id {}", id);

        final Patient patient = patientService.getPatientById(id, userDetails.getRole());
        final List<Appointment> appointments = appointmentService.getAllAppointmentForPatient(patient);

        LOGGER.info("Found patient {} with {} appointments", patient, appointments.size());
        LOGGER.debug("Appointments: {}", appointments);

        final ModelAndView model = new ModelAndView("patient");
        model.addObject("patient", patient);
        model.addObject("appointments", appointments);
        return model;
    }

    @GetMapping
    @PreAuthorize("@authorizationService.canReadAllPatients(principal)")
    public ModelAndView getAllPatientsPage(@AuthenticationPrincipal final CustomUser userDetails) {
        LOGGER.info("Getting all patients page");

        final List<Patient> patients = patientService.getAllPatients(userDetails.getRole(), userDetails.getPatient_id());

        LOGGER.info("Found {} patients", patients.size());
        LOGGER.debug("Patients: {}", patients);

        final ModelAndView model = new ModelAndView("all_patients");
        model.addObject("patients", patients);
        return model;
    }

    @GetMapping("/new")
    @PreAuthorize("@authorizationService.canCreatePatient(principal)")
    public ModelAndView showCreatePatientForm() {
        LOGGER.info("Showing create patient page");

        final ModelAndView modelAndView = new ModelAndView("create_patient");
        modelAndView.addObject("patient", new Patient());
        return modelAndView;
    }

    @PostMapping
    @PreAuthorize("@authorizationService.canCreatePatient(principal)")
    public String createPatient(@ModelAttribute final PatientDto patient) {
        LOGGER.info("Creating patient: {}", patient);
        patientService.createPatient(patientMapper.toPatient(patient));
        return "redirect:/patients"; // or wherever you want after saving
    }

    @RequestMapping("update")
    @PreAuthorize("@authorizationService.canUpdateProfilePatient(principal)")
    public ModelAndView updateProfile(@AuthenticationPrincipal CustomUser userDetails) {
        final ModelAndView modelAndView = new ModelAndView("update_patient");

        modelAndView.addObject("patient_id", userDetails.getPatient_id());

        return modelAndView;
    }


    @RequestMapping("edit/{id}")
    @PreAuthorize("authorizationService.canAccessEditPagePatient(principal, #id)")
    public ModelAndView editProfile(@PathVariable("id") Integer id) {
        final ModelAndView modelAndView = new ModelAndView("update_patient");

        modelAndView.addObject("patient_id", id);

        return modelAndView;
    }
}
