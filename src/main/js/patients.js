import {loopOnDeleteButtonsAndAddEventListener} from "./forms.js";

console.log("Welcome to the patients page");

document.addEventListener("DOMContentLoaded", () => {
    loopOnDeleteButtonsAndAddEventListener("Patient");
});
