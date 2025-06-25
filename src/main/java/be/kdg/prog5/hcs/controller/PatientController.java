package be.kdg.prog5.hcs.controller;

import java.util.List;
import be.kdg.prog5.hcs.domain.Appointment;
import be.kdg.prog5.hcs.domain.Patient;
import be.kdg.prog5.hcs.security.CustomUser;
import be.kdg.prog5.hcs.service.AppointmentService;
import be.kdg.prog5.hcs.service.PatientService;
import be.kdg.prog5.hcs.webapi.dto.PatientDto;
import be.kdg.prog5.hcs.webapi.dto.mapper.PatientMapper;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

/**
 * Controller for the patient pages.
 */
@Controller
@AllArgsConstructor
@RequestMapping("/patients")
public class PatientController {
    /**
     * Logger for the PatientController.
     */
    private final Logger logger = LoggerFactory.getLogger(PatientController.class);
    /**
     * Service for handling patients and their appointments.
     */
    private final PatientService patService;
    /**
     * Service for handling appointments related to patients.
     */
    private final AppointmentService appService;
    /**
     * Mapper for converting between Patient and PatientDto.
     */
    private final PatientMapper patMapper;
    /**
     *  Constant for the patient page view name.
     */
    private static final String PATIENT = "patient";


    /**
     * Getter for the patient page.
     *
     * @param patId       id of the patient
     * @param userDetails user details of the logged-in user
     * @return model and view for the patient page
     */
    @GetMapping("{id}")
    @PreAuthorize("@authorizationService.canReadPatient(principal, #patId)")
    public ModelAndView getPatientPage(
            @PathVariable("id") final int patId,
            @AuthenticationPrincipal final CustomUser userDetails
    ) {
        this.logger.info("Getting patient page for patient with id {}", patId);

        final Patient patient = this.patService.getPatientById(patId, userDetails.getRole());
        final List<Appointment> appointments = this.appService.getAllAppointmentForPatient(patient);

        this.logger.info("Found patient {} with {} appointments", patient, appointments.size());
        this.logger.debug("Appointments: {}", appointments);

        final ModelAndView model = new ModelAndView(PATIENT);
        model.addObject(PATIENT, patient);
        model.addObject("appointments", appointments);
        return model;
    }

    /**
     * Getter for the all-patients page.
     *
     * @param userDetails user details of the logged-in user
     * @return model and view for the all-patients page
     */
    @GetMapping
    @PreAuthorize("@authorizationService.canReadAllPatientsPage(principal)")
    public ModelAndView getAllPatientsPage(@AuthenticationPrincipal final CustomUser userDetails) {
        this.logger.info("Getting all patients page");

        final List<Patient> patients = this.patService.getAllPatients(userDetails.getRole(), userDetails.getPatientId());

        this.logger.info("Found {} patients", patients.size());
        this.logger.debug("Patients: {}", patients);

        final ModelAndView model = new ModelAndView("all_patients");
        model.addObject("patients", patients);
        return model;
    }

    /**
     * Getter for the creation patient page.
     *
     * @return model and view for the creation patient page
     */
    @GetMapping("/new")
    @PreAuthorize("@authorizationService.canCreatePatient(principal)")
    public ModelAndView showCreatePatientForm() {
        this.logger.info("Showing create patient page");

        final ModelAndView modelAndView = new ModelAndView("create_patient");
        modelAndView.addObject(PATIENT, new Patient());
        return modelAndView;
    }

    /**
     * Post mapping for the creation patient page.
     *
     * @param patient patient to be created
     * @return redirect to the all-patients page
     */
    @PostMapping
    @PreAuthorize("@authorizationService.canCreatePatient(principal)")
    public String createPatient(@ModelAttribute final PatientDto patient) {
        this.logger.info("Creating patient: {}", patient);
        this.patService.createPatient(this.patMapper.toPatient(patient));
        return "redirect:/patients"; // or wherever you want after saving
    }

    /**
     * Getter for the update patient page.
     *
     * @param userDetails user details of the logged-in user
     * @return model and view for the update patient page
     */
    @RequestMapping("update")
    @PreAuthorize("@authorizationService.canUpdateProfilePatient(principal)")
    public ModelAndView updateProfile(@AuthenticationPrincipal final CustomUser userDetails) {
        final ModelAndView modelAndView = new ModelAndView("update_patient");

        modelAndView.addObject("patient_id", userDetails.getPatientId());

        return modelAndView;
    }


    /**
     * Getter for the edit patient page.
     *
     * @param patId id of the patient to be edited
     * @return model and view for the update patient page
     */
    @RequestMapping("edit/{id}")
    @PreAuthorize("@authorizationService.canAccessEditPagePatient(principal, #patId)")
    public ModelAndView editProfile(@PathVariable("id") final Integer patId) {
        final ModelAndView modelAndView = new ModelAndView("update_patient");

        modelAndView.addObject("patient_id", patId);

        return modelAndView;
    }
}
