import {formatDate, safeFetch} from "./tools.js";
import {loopOnDeleteButtonsAndAddEventListener} from "./forms.js";

console.log("Welcome to the appointments page");

document.addEventListener("DOMContentLoaded", function () {
    const tableBody = document.getElementById("appointments-table-body");

    // Initial fetch of appointments
    // with an empty search term to load all appointments
    // that the user has access to
    fetchAppointments(tableBody, "");

    // Lock the auto-submit search form
    // to prevent default submission behavior
    lockAutoSubmitSearchForm();

    // Add event listener for search input
    addEventListenerSearchInput(tableBody);
});

function lockAutoSubmitSearchForm() {
    const searchForm = document.getElementById("search-form");
    // Prevent default form submission behavior
    searchForm.addEventListener("submit", function (e) {
        e.preventDefault();
    });
}

function addEventListenerSearchInput(tableBody) {
    const searchInput = document.getElementById("search-input");
    let debounceTimer;
    // Debounced live search
    searchInput.addEventListener("input", () => {
        clearTimeout(debounceTimer);
        debounceTimer = setTimeout(() => {
            const searchTerm = searchInput.value.trim();
            fetchAppointments(tableBody, searchTerm);
        }, 300);
    });
}

function fetchAppointments(tableBody, searchTerm = "") {
    const baseUrl = "/api/appointments";
    const url = searchTerm ? `${baseUrl}?searchTerm=${encodeURIComponent(searchTerm)}` : baseUrl;

    safeFetch(url)
        .then(appointments => {
            // generate table body or placeholder if no appointments found
            tableBody.innerHTML = (appointments ? generateRows(appointments) : generateEmptyRow());
            // Add event listener for delete buttons
            loopOnDeleteButtonsAndAddEventListener("Appointment");
        })
        .catch(error => {
            console.error("Error fetching appointments:", error);
        });
}

function generateRows(appointments) {
    return appointments.map(apt => `
        <tr>
            <td><a href="/appointments/${apt.id}" target="_blank">${apt.id}</a></td>
            <td>${formatDate(new Date(apt.dateAppointment))}</td>
            <td>${apt.patient.name} ${apt.patient.surname}</td>
            <td>${apt.doctor.name} ${apt.doctor.surname}</td>
            <td>${apt.location || 'To be determined'}</td>
            ${actionHeaderExists() ? `<td>${generateActionsHTML(apt.id)}</td>` : ''}
        </tr>
    `).join('');
}

function actionHeaderExists() {
    return document.getElementById("actions-header") !== null
}

function generateActionsHTML(appointmentId) {
    return `
        <a class="btn btn-primary me-2" href="/appointments/edit/${appointmentId}">Edit</a>
        <button class="btn btn-danger deleteAppointment" data-id="${appointmentId}">Delete</button>
    `;
}

function generateEmptyRow() {
    return '<tr><td colspan="5">No results found</td></tr>';
}