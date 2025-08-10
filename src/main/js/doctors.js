import {loopOnDeleteButtonsAndAddEventListener} from "./forms.js";

console.log("Welcome to the doctors page");

document.addEventListener("DOMContentLoaded", () => {
    loopOnDeleteButtonsAndAddEventListener("Doctor");
});