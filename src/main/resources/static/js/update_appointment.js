import {formatDateForBackend, safeFetch} from "./tools.js";
import {formAppointment, REQUEST_TYPES} from "./forms.js";

console.log("Welcome to the update appointment page");

document.addEventListener('DOMContentLoaded', () => {
    const appointmentId = document.getElementById('appointmentId').value;
    formAppointment(REQUEST_TYPES.UPDATE, appointmentId).then(() => console.log("Form loaded"));
});