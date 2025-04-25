console.log("Welcome to the appointments page");


document.addEventListener("DOMContentLoaded", function () {
    const tableBody = document.getElementById("appointments-table-body");
    const searchForm = document.getElementById("search-form");
    const searchInput = document.getElementById("search-input");

    let debounceTimer;

    function fetchAppointments(searchTerm = "") {
        const baseUrl = "http://localhost:8081/api/appointments";
        const url = searchTerm ? `${baseUrl}?searchTerm=${encodeURIComponent(searchTerm)}` : baseUrl;

        fetch(url)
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
                    locationCell.textContent = appointment.location;

                    row.appendChild(idCell);
                    row.appendChild(dateTimeCell);
                    row.appendChild(patientCell);
                    row.appendChild(doctorCell);
                    row.appendChild(locationCell);

                    tableBody.appendChild(row);
                });
            })
            .catch(error => {
                if(error.message === "No content"){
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

function formatDate(date) {
    const day = String(date.getDate()).padStart(2, '0');
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const year = date.getFullYear();
    const hours = String(date.getHours()).padStart(2, '0');
    const minutes = String(date.getMinutes()).padStart(2, '0');

    return `${day}-${month}-${year} at ${hours}:${minutes}`;
}


