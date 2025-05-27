import {formatDate, safeFetch} from "./tools.js";

console.log("Welcome to the doctor page");

document.addEventListener("DOMContentLoaded", function () {
    // Extract the doctor ID from the URL path
    const pathParts = window.location.pathname.split("/");
    const doctorId = pathParts[pathParts.length - 1];

    // Fetch doctor data from the API
    safeFetch(`/api/doctors/${doctorId}`)
        .then(doctor => {
            document.getElementById("doctorName").textContent = doctor.name || "N/A";
            document.getElementById("doctorSurname").textContent = doctor.surname || "N/A";
            document.getElementById("doctorEmail").textContent = doctor.email || "N/A";
            document.getElementById("doctorGender").textContent = doctor.gender || "N/A";
            const birthDateElement = document.getElementById("doctorBirthDate");
            if (birthDateElement) {
                birthDateElement.textContent = formatDate(new Date(doctor.birthDate), false) || "N/A";
            }
        })
        .catch(error => {
            console.error("Failed to load doctor data:", error);
            alert("Failed to load doctor data. Please try again later.");
        });
});