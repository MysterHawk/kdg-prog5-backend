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

/**
 * Controller for the patient pages.
 */
@Controller
@RequestMapping("/patients")
public class PatientController {
    private final Logger LOGGER = LoggerFactory.getLogger(PatientController.class);
    private final PatientService patientService;
    private final AppointmentService appointmentService;
    private final PatientMapper patientMapper;

    /**
     * @param patientService patient service
     * @param appointmentService appointment service
     * @param patientMapper patient mapper
     */
    public PatientController(final PatientService patientService, final AppointmentService appointmentService, final PatientMapper patientMapper) {
        this.patientService = patientService;
        this.appointmentService = appointmentService;
        this.patientMapper = patientMapper;
    }

    /**
     *  Getter for the patient page.
     *
     * @param id id of the patient
     * @param userDetails user details of the logged in user
     * @return model and view for the patient page
     */
    @GetMapping("{id}")
    @PreAuthorize("@authorizationService.canReadPatient(principal, #id)")
    public ModelAndView getPatientPage(
            @PathVariable final int id,
            @AuthenticationPrincipal final CustomUser userDetails
    ) {
        this.LOGGER.info("Getting patient page for patient with id {}", id);

        final Patient patient = this.patientService.getPatientById(id, userDetails.getRole());
        final List<Appointment> appointments = this.appointmentService.getAllAppointmentForPatient(patient);

        this.LOGGER.info("Found patient {} with {} appointments", patient, appointments.size());
        this.LOGGER.debug("Appointments: {}", appointments);

        final ModelAndView model = new ModelAndView("patient");
        model.addObject("patient", patient);
        model.addObject("appointments", appointments);
        return model;
    }

    /**
     * Getter for the all patients page.
     *
     * @param userDetails user details of the logged in user
     * @return model and view for the all patients page
     */
    @GetMapping
    @PreAuthorize("@authorizationService.canReadAllPatientsPage(principal)")
    public ModelAndView getAllPatientsPage(@AuthenticationPrincipal final CustomUser userDetails) {
        this.LOGGER.info("Getting all patients page");

        final List<Patient> patients = this.patientService.getAllPatients(userDetails.getRole(), userDetails.getPatient_id());

        this.LOGGER.info("Found {} patients", patients.size());
        this.LOGGER.debug("Patients: {}", patients);

        final ModelAndView model = new ModelAndView("all_patients");
        model.addObject("patients", patients);
        return model;
    }

    /**
     * Getter for the create patient page.
     *
     * @return model and view for the create patient page
     */
    @GetMapping("/new")
    @PreAuthorize("@authorizationService.canCreatePatient(principal)")
    public ModelAndView showCreatePatientForm() {
        this.LOGGER.info("Showing create patient page");

        final ModelAndView modelAndView = new ModelAndView("create_patient");
        modelAndView.addObject("patient", new Patient());
        return modelAndView;
    }

    /**
     * Post mapping for the create patient page.
     *
     * @param patient patient to be created
     * @return redirect to the all patients page
     */
    @PostMapping
    @PreAuthorize("@authorizationService.canCreatePatient(principal)")
    public String createPatient(@ModelAttribute final PatientDto patient) {
        this.LOGGER.info("Creating patient: {}", patient);
        this.patientService.createPatient(this.patientMapper.toPatient(patient));
        return "redirect:/patients"; // or wherever you want after saving
    }

    /**
     * Getter for the update patient page.
     *
     * @param userDetails user details of the logged in user
     * @return model and view for the update patient page
     */
    @RequestMapping("update")
    @PreAuthorize("@authorizationService.canUpdateProfilePatient(principal)")
    public ModelAndView updateProfile(@AuthenticationPrincipal final CustomUser userDetails) {
        final ModelAndView modelAndView = new ModelAndView("update_patient");

        modelAndView.addObject("patient_id", userDetails.getPatient_id());

        return modelAndView;
    }


    /**
     * Getter for the edit patient page.
     *
     * @param id id of the patient to be edited
     * @return model and view for the update patient page
     */
    @RequestMapping("edit/{id}")
    @PreAuthorize("@authorizationService.canAccessEditPagePatient(principal, #id)")
    public ModelAndView editProfile(@PathVariable("id") final Integer id) {
        final ModelAndView modelAndView = new ModelAndView("update_patient");

        modelAndView.addObject("patient_id", id);

        return modelAndView;
    }
}
