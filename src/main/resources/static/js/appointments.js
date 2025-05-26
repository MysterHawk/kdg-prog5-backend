import {formatDate} from "./tools.js";

console.log("Welcome to the appointments page");

// Check if the action header exists
const actionHeaderExists = document.getElementById("actions-header") !== null

document.addEventListener("DOMContentLoaded", function () {
    const tableBody = document.getElementById("appointments-table-body");
    const searchForm = document.getElementById("search-form");
    const searchInput = document.getElementById("search-input");

    let debounceTimer;

    function fetchAppointments(searchTerm = "") {
        const baseUrl = "/api/appointments";
        const url = searchTerm ? `${baseUrl}?searchTerm=${encodeURIComponent(searchTerm)}` : baseUrl;

        fetch(url, {
            method: "GET",
            headers: {
                "Content-Type": "application/json"
            }
        })
            .then(response => {
                if (response.status === 204) {
                    // No content, handle accordingly (down below)
                    return Promise.reject(new Error("No content"));
                }

                if (!response.ok) {
                    throw new Error("Failed to fetch: " + response.statusText);
                }
                return response.json();
            })
            .then(appointments => {
                tableBody.innerHTML = "";
                appointments.forEach(appointment => {
                    const row = document.createElement("tr");

                    const idCell = document.createElement("td");
                    const idLink = document.createElement("a");
                    idLink.href = `/appointments/${appointment.id}`;
                    idLink.textContent = appointment.id;
                    idLink.target = "_blank";
                    idLink.rel = "noopener noreferrer";
                    idCell.appendChild(idLink);

                    const dateTimeCell = document.createElement("td");
                    const date = formatDate(new Date(appointment.dateAppointment));
                    dateTimeCell.textContent = date.toLocaleString();

                    const patientCell = document.createElement("td");
                    const patientLink = document.createElement("a");
                    patientLink.href = `/patients/${appointment.patient.id}`;
                    patientLink.textContent = `${appointment.patient.name} ${appointment.patient.surname}`;
                    patientLink.target = "_blank";
                    patientLink.rel = "noopener noreferrer";
                    patientCell.appendChild(patientLink);

                    const doctorCell = document.createElement("td");
                    const doctorLink = document.createElement("a");
                    doctorLink.href = `/doctors/${appointment.doctor.id}`;
                    doctorLink.textContent = `${appointment.doctor.name} ${appointment.doctor.surname}`;
                    doctorLink.target = "_blank";
                    doctorLink.rel = "noopener noreferrer";
                    doctorCell.appendChild(doctorLink);

                    const locationCell = document.createElement("td");
                    locationCell.textContent = (appointment.location ? appointment.location : "To be determined");

                    // action cell (edit/delete functions)
                    const actionsCell = document.createElement("td");

                    if (actionHeaderExists) {
                        const editButton = document.createElement("button");
                        editButton.classList.add("btn", "btn-primary", "me-2");
                        editButton.textContent = "Edit";
                        editButton.addEventListener("click", () => editAppointment(appointment.id));
                        actionsCell.appendChild(editButton);

                        // delete button
                        const deleteButton = document.createElement("button");
                        deleteButton.classList.add("btn", "btn-danger");
                        deleteButton.textContent = "Delete";
                        deleteButton.addEventListener("click", () => deleteAppointment(appointment.id));
                        actionsCell.appendChild(deleteButton);
                    }

                    row.appendChild(idCell);
                    row.appendChild(dateTimeCell);
                    row.appendChild(patientCell);
                    row.appendChild(doctorCell);
                    row.appendChild(locationCell);

                    if (actionHeaderExists) {
                        row.appendChild(actionsCell);
                    }

                    tableBody.appendChild(row);
                });
            })
            .catch(error => {
                if (error.message === "No content") {
                    // Handle No Content (204) status: No appointments found
                    tableBody.innerHTML = "";
                    const row = document.createElement("tr");
                    const cell = document.createElement("td");
                    cell.setAttribute("colspan", "5"); // Span across all columns
                    cell.textContent = "No results found";
                    row.appendChild(cell);
                    tableBody.appendChild(row);
                    // Don't log this as an error since 204 is an expected response
                    return;
                }
                // Log actual errors
                console.error("Error fetching appointments:", error);
            });
    }

    function deleteAppointment(appointmentId) {
        if (!confirm(`Are you sure you want to delete appointment with ID ${appointmentId}?`))
            return;

        fetch(`/api/appointments/${appointmentId}`, {
            method: "DELETE",
        })
            .then(response => {
                if (!response.ok) {
                    throw new Error("Failed to delete appointment");
                }
                // Refresh the table after successful deletion
                fetchAppointments();
            })
            .catch(error => console.error("Error deleting appointment:", error));
    }

    function editAppointment(appointmentId) {
        // Redirect to the edit page with the appointment ID
        window.location.href = `/appointments/edit/${appointmentId}`;
    }

    // Initial load
    fetchAppointments();

    // Prevent default form submission behavior
    searchForm.addEventListener("submit", function (e) {
        e.preventDefault(); // This is the JS equivalent of return false
    });

    // Debounced live search
    searchInput.addEventListener("input", () => {
        clearTimeout(debounceTimer);
        debounceTimer = setTimeout(() => {
            const searchTerm = searchInput.value.trim();
            fetchAppointments(searchTerm);
        }, 300);
    });
});




