package be.kdg.prog5.hcs.domain.enums;


/**
 * This enum is used to determine the role of a user.
 */
@SuppressWarnings("PMD.DataClass")
public enum UserRole {
    /**
     * ADMIN: Can do everything.
     */
    ADMIN,
    /**
     * DOCTOR: Can do everything except managing users.
     */
    DOCTOR,
    /**
     * PATIENT: Can only view his own data (appointments/prescriptions).
     */
    PATIENT,
    /**
     * GUEST: Can only view the home page and doctors.
     */
    GUEST;

    /**
     * This method is used to determine if the user is an admin.
     *
     * @return true if the user is an admin.
     */
    public boolean isAdmin() {
        return this == ADMIN;
    }

    /**
     * This method is used to determine if the user is a doctor.
     *
     * @return true if the user is a doctor.
     */
    public boolean isDoctor() {
        return this == DOCTOR;
    }

    /**
     * This method is used to determine if the user is a patient.
     *
     * @return true if the user is a patient.
     */
    public boolean isPatient() {
        return this == PATIENT;
    }

    /**
     * This method is used to determine if the user is a guest.
     *
     * @return true if the user is a guest.
     */
    public boolean isGuest() {
        return this == GUEST;
    }
}
