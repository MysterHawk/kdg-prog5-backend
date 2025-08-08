import { formAppointment, REQUEST_TYPES } from "./forms.js";

console.log("Welcome in the create appointment page");

document.addEventListener("DOMContentLoaded", () => {
  formAppointment(REQUEST_TYPES.CREATE).then(() => console.log("Form loaded"));
});
