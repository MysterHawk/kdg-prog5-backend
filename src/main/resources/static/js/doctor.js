import {formatDate} from "./tools.js";

console.log("Welcome to the doctor page");

document.addEventListener("DOMContentLoaded", function () {
    // Extract the doctor ID from the URL path
    const pathParts = window.location.pathname.split("/");
    const doctorId = pathParts[pathParts.length - 1];

    // Fetch doctor data from the API
    fetch(`/api/doctors/${doctorId}`,
        {
            method: "GET",
            headers: {
                "Content-Type": "application/json"
            }
        })
        .then(response => {
            if (!response.ok) {
                throw new Error(`HTTP error! Status: ${response.status}`);
            }
            return response.json();
        })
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
        });
});