import {formatDateForBackend, getLoggedUserRole, getUrlParameter, safeFetch} from "./tools.js";
import {alertAsync, confirmAsync, removeRowTable} from "./ui.js";

// Constants
const REQUEST_TYPES = {
    CREATE: "CREATE",
    UPDATE: "UPDATE",
};

const PRESCRIPTION_TYPES = [
    "MEDICATION",
    "THERAPY",
    "DIET",
    "LAB_TEST",
    "REFILL",
    "MEDICAL_LEAVE",
    "OTHER",
];

const entityTypes = ["patient", "doctor", "appointment"];

export function loopOnDeleteButtonsAndAddEventListener(entityType) {
    const deleteButtons = document.querySelectorAll(`.delete${entityType}`);
    deleteButtons.forEach(button => {
        button.addEventListener("click", async (e) => {
            // Delete the entity
            await deleteEntity(entityType.toLowerCase() + "s", e.target.dataset.id, e);
        });
    });
}

function getEntityName(entityType) {
    // firs letter is capitalized, last letter is removed (s)
    return entityType.charAt(0).toUpperCase() + entityType.slice(1, -1);
}

async function deleteEntity(entityType, entityId, e) {
    if (!await confirmAsync(`Are you sure you want to delete this ${entityType.slice(0, -1)}?`)) return;

    safeFetch(`/api/${entityType}/${entityId}`, "DELETE").then(async response => {
        if (response.ok) {
            await alertAsync(`${getEntityName(entityType)} with ID ${entityId} deleted successfully!`);
            // Remove the row from the table
            removeRowTable(e);
        } else {
            await alertAsync(`Failed to delete ${entityType}!`);
            console.log(`Failed to delete ${entityType}:`, response.statusText);
        }
    }).catch(err => {
        console.error(`Failed to delete ${entityType}:`, err);
        alertAsync(`Failed to delete ${entityType}. Please check the console for details.`);
    });
}

export function setupUpdateForm(entityType) {
    const updateForm = document.getElementById("update-user-form");
    const entityId = document.getElementById(`${entityType}Id`).value;

    const fields = {
        name: document.getElementById("name"),
        surname: document.getElementById("surname"),
        email: document.getElementById("email"),
        gender: document.getElementById("gender"),
        birthDate: document.getElementById("birthDate"),
    };

    let initialData = {};

    // Fetch initial data
    safeFetch(`/api/${entityType}s/${entityId}`, "GET")
        .then(data => {
            for (const key in fields) {
                if (fields[key]) {
                    fields[key].value = data[key];
                    initialData[key] = data[key];
                }
            }
        }).catch(error => {
        console.error("Error fetching initial data:", error);
        alertAsync(`Failed to fetch data for ${entityType}, ${error}}`);
    });

    // Submit updated data
    updateForm.addEventListener("submit", function (event) {
        event.preventDefault();

        const updatedData = {};

        for (const key in fields) {
            if (fields[key] && fields[key].value !== initialData[key]) {
                updatedData[key] = fields[key].value;
            }
        }

        if (Object.keys(updatedData).length === 0) {
            alertAsync("No changes detected.");
            return;
        }

        safeFetch(`/api/${entityType}s/${entityId}`, "PATCH", updatedData).then(response => {
            if (response.ok) {
                alertAsync(`${entityType} updated successfully!`).then(() => {
                    window.location.href = "/";
                });
            } else {
                alertAsync(`Failed to update ${entityType}.`);
            }
        }).catch(error => {
            console.error("Error during update:", error);
            alertAsync(`An error occurred while updating the ${entityType}.`);
        });
    });
}

/**
 * Main function to handle appointment forms for both create and update operations
 * @param {string} typeRequest - Either 'CREATE' or 'UPDATE'
 * @param {string|null} appointmentId - Required for UPDATE, null for CREATE
 */
export async function formAppointment(typeRequest = REQUEST_TYPES.CREATE, appointmentId = null) {
    const isUpdate = typeRequest === REQUEST_TYPES.UPDATE;

    // Validate parameters
    if (isUpdate && !appointmentId) {
        throw new Error("Appointment ID is required for UPDATE operation");
    }

    // Get form elements
    const formId = isUpdate ? "updateAppointmentForm" : "createAppointmentForm";
    const form = document.getElementById(formId);
    const patientSelect = document.getElementById("patientId");
    const doctorSelect = document.getElementById("doctorId");
    const dateAppointment = document.getElementById("dateAppointment");
    const location = document.getElementById("location");
    const prescriptionsContainer = document.getElementById("prescriptionsContainer");
    const addPrescriptionBtn = document.getElementById("addPrescriptionBtn");

    if (!form) {
        throw new Error(`Form with ID '${formId}' not found`);
    }

    // State variables for update mode
    let originalAppointmentData = {};
    let deletedPrescriptionIds = [];

    // Initialize the form
    await initializeForm();

    // Set up event listeners
    setupEventListeners();

    console.log(`Appointment form initialized for ${typeRequest} mode`);

    function populateDateTime(inputDatetimeLocal) {
        const now = new Date();
        now.setSeconds(0, 0); // Strip seconds/milliseconds
        const offset = now.getTimezoneOffset();
        const localISOTime = new Date(now.getTime() - offset * 60 * 1000)
            .toISOString()
            .slice(0, 16); // Format: yyyy-MM-ddTHH:mm

        inputDatetimeLocal.min = localISOTime;
        inputDatetimeLocal.value = localISOTime;
    }

    /**
     * Initialize form by populating dropdowns and form data
     */
    async function initializeForm() {
        try {
            // Always fetch patients and doctors
            const [patients, doctors] = await Promise.all([
                safeFetch("/api/patients"),
                safeFetch("/api/doctors"),
            ]);

            // Check if data is full
            if (patients && doctors) {
                // Populate dropdowns
                populateSelect(patientSelect, patients);
                populateSelect(doctorSelect, doctors, getUrlParameter("doctorId"));

                // For update mode, also fetch and populate appointment data
                if (isUpdate) {
                    const appointment = await safeFetch(`/api/appointments/${appointmentId}`);
                    populateFormWithAppointmentData(appointment);
                    setupPrescriptions(appointment.prescriptions);

                    // Store original data for comparison
                    originalAppointmentData = {
                        patientId: appointment.patient.id,
                        doctorId: appointment.doctor.id,
                        dateAppointment: appointment.dateAppointment,
                        location: appointment.location,
                    };
                } else {
                    populateDateTime(dateAppointment);
                }
            } else {
                alertAsync("User-error, please add first some patients and doctors to the application").then(() => {
                    window.location.href = "/";
                });
            }
        } catch (error) {
            console.error("Error initializing form:", error);
            await alertAsync("Failed to initialize form. Please refresh the page.");
        }
    }

    /**
     * Populate a select element with options
     */
    function populateSelect(selectElement, items, selectedId = null, itemKey = "name", idKey = "id") {
        // Clear existing options except the first one (placeholder)
        const placeholder = selectElement.querySelector("option[disabled]");
        selectElement.innerHTML = "";
        if (placeholder) {
            selectElement.appendChild(placeholder);
        }

        // Auto-select the only item if there is exactly one and no selectedId is provided
        if (items.length === 1 && selectedId === null) {
            selectedId = items[0][idKey];
        }

        items.forEach(item => {
            const option = document.createElement("option");
            option.value = item[idKey];
            option.textContent = item[itemKey];
            if (item[idKey] === selectedId) {
                option.selected = true;
            }
            selectElement.appendChild(option);
        });
    }

    /**
     * Populate form fields with appointment data (update mode)
     */
    function populateFormWithAppointmentData(appointment) {
        patientSelect.value = appointment.patient.id;
        doctorSelect.value = appointment.doctor.id;
        dateAppointment.value = appointment.dateAppointment;
        location.value = appointment.location;
    }

    /**
     * Setup prescriptions container with existing prescriptions (update mode)
     */
    function setupPrescriptions(prescriptions) {
        prescriptionsContainer.innerHTML = "";
        prescriptions.forEach(prescription => {
            prescriptionsContainer.appendChild(createPrescriptionForm(prescription));
        });
    }

    /**
     * Create a prescription form element
     */
    function createPrescriptionForm(prescription = {}) {
        const wrapper = document.createElement("div");
        wrapper.classList.add("prescription-edit", "border", "p-2", "mb-2", "rounded");
        wrapper.dataset.id = prescription.id || "";

        const prescriptionTypeOptions = PRESCRIPTION_TYPES
            .map(type =>
                `<option value="${type}" ${prescription.prescriptionType === type ? "selected" : ""}>${type}</option>`
            )
            .join("");

        wrapper.innerHTML = `
            <div class="row g-2">
                <div class="col-md-3">
                    <input type="text" name="name" value="${
            prescription.name || ""
        }" class="form-control" placeholder="Name" required>
                </div>
                <div class="col-md-2">
                    <input type="number" name="quantity" value="${
            prescription.quantity || 1
        }" class="form-control" placeholder="Qty" min="1" required>
                </div>
                <div class="col-md-3">
                    <input type="text" name="description" value="${
            prescription.description || ""
        }" class="form-control" placeholder="Description" required>
                </div>
                <div class="col-md-3">
                    <select name="prescriptionType" class="form-select" required>
                        ${prescriptionTypeOptions}
                    </select>
                </div>
                <div class="col-md-1 d-flex align-items-center">
                    <button type="button" class="btn btn-danger btn-sm delete-prescription">✖</button>
                </div>
            </div>
        `;

        return wrapper;
    }

    /**
     * Set up all event listeners
     */
    function setupEventListeners() {
        // Form submit handler
        form.addEventListener("submit", handleFormSubmit);

        // Add prescription button
        if (addPrescriptionBtn) {
            addPrescriptionBtn.addEventListener("click", () => {
                prescriptionsContainer.appendChild(createPrescriptionForm());
            });
        }

        // Delete prescription handler (using event delegation)
        if (prescriptionsContainer) {
            prescriptionsContainer.addEventListener("click", (e) => {
                if (e.target.classList.contains("delete-prescription")) {
                    const wrapper = e.target.closest(".prescription-edit");
                    const id = wrapper.dataset.id;

                    // For update mode, track deleted prescriptions
                    if (isUpdate && id) {
                        deletedPrescriptionIds.push(id);
                    }

                    wrapper.remove();
                }
            });
        }
    }

    /**
     * Handle form submission
     */
    async function handleFormSubmit(event) {
        event.preventDefault();

        try {
            if (isUpdate) {
                await handleUpdateSubmit();
            } else {
                await handleCreateSubmit();
            }
        } catch (error) {
            console.error("Form submission error:", error);
            await alertAsync(`Failed to ${isUpdate ? "update" : "create"} appointment: ${error.message}`);
        }
    }

    /**
     * Handle create form submission
     */
    async function handleCreateSubmit() {
        const formData = new FormData(form);
        const data = Object.fromEntries(formData.entries());

        // Format date
        if (data.dateAppointment) {
            const original = new Date(data.dateAppointment);
            data.dateAppointment = formatDateForBackend(original);
        }

        // Ignore form role — use logged-in role is used only to call correct endpoint.
        // Backend enforces access; wrong endpoint for logged-in user gets a 403.
        const userRole = getLoggedUserRole();

        // if userRole is not set, alert the user
        // and do not proceed with appointment creation
        if (!userRole) {
            await alertAsync("You must be logged in to create an appointment.");
            return;
        }

        // Create the appointment first
        const response = await safeFetch(`/api/appointments/${userRole}`, "POST", data);

        if (!response.ok) {
            throw new Error("Failed to create appointment");
        }

        // Get the created appointment ID from response
        const createdAppointment = await response.json();
        const newAppointmentId = createdAppointment.id;

        // Create prescriptions if any exist
        const prescriptionDivs = document.querySelectorAll(".prescription-edit");
        if (prescriptionDivs.length > 0) {
            await createPrescriptions(newAppointmentId, prescriptionDivs);
        }

        alertAsync("Appointment created successfully!").then(() => {
            window.location.href = "/appointments";
        });
    }

    /**
     * Handle update form submission
     */
    async function handleUpdateSubmit() {
        const appointmentChanges = checkForAppointmentChanges();

        // Update appointment if there are changes
        if (Object.keys(appointmentChanges).length > 0) {
            const patchResponse = await safeFetch(
                `/api/appointments/${appointmentId}`,
                "PATCH",
                appointmentChanges,
            );

            if (!patchResponse.ok) {
                throw new Error("Failed to update appointment");
            }
        }

        // Handle prescriptions only if doctor is not changed
        if (!appointmentChanges.doctorId) {
            await handlePrescriptionUpdates();
        }

        alertAsync("✅ Appointment and prescriptions updated successfully!").then(() => {
            deletedPrescriptionIds.length = 0; // Clear the array
            window.location.href = "/appointments";
        });
    }

    /**
     * Check for changes in appointment data (update mode)
     */
    async function checkForAppointmentChanges() {
        const changedFields = {};

        const currentPatientId = parseInt(patientSelect.value);
        if (currentPatientId !== originalAppointmentData.patientId) {
            changedFields.patientId = currentPatientId;
        }

        const currentDoctorId = parseInt(doctorSelect.value);
        if (currentDoctorId !== originalAppointmentData.doctorId) {
            changedFields.doctorId = currentDoctorId
        }

        // Format dates for comparison
        const currentDateAppointment = formatDateForBackend(new Date(originalAppointmentData.dateAppointment));
        const updatedDate = formatDateForBackend(new Date(dateAppointment.value));

        if (currentDateAppointment !== updatedDate) {
            changedFields.dateAppointment = updatedDate;
        }

        const currentLocation = location.value;
        if (currentLocation !== originalAppointmentData.location) {
            changedFields.location = currentLocation;
        }

        return changedFields;
    }

    /**
     * Extract and validate prescription data from a prescription div element
     * @param {HTMLElement} div - The prescription div element
     * @returns {Object} - Validated prescription data
     * @throws {Error} - If validation fails
     */
    function extractPrescriptionData(div) {
        const name = div.querySelector("[name=\"name\"]").value;
        const quantity = parseInt(div.querySelector("[name=\"quantity\"]").value);
        const description = div.querySelector("[name=\"description\"]").value;
        const prescriptionType = div.querySelector("[name=\"prescriptionType\"]").value;

        // Validate prescription data
        if (!name || !quantity || !description || !prescriptionType) {
            throw new Error("Please fill in all prescription fields");
        }

        return {
            name,
            quantity,
            description,
            prescriptionType,
        };
    }

    /**
     * Create prescriptions for a given appointment ID
     */
    async function createPrescriptions(appointmentId, prescriptionDivs) {
        for (const div of prescriptionDivs) {
            const prescriptionData = extractPrescriptionData(div);

            const body = {
                ...prescriptionData,
                appointmentId: appointmentId,
            };

            const response = await safeFetch("/api/prescriptions", "POST", body);

            if (!response.ok) {
                throw new Error(`Failed to create prescription: ${prescriptionData.name}`);
            }
        }
    }

    /**
     * Handle prescription updates (create, update, delete)
     */
    async function handlePrescriptionUpdates() {
        // Delete removed prescriptions
        for (const id of deletedPrescriptionIds) {
            const res = await safeFetch(`/api/prescriptions/${id}`, "DELETE");
            if (!res.ok) {
                throw new Error(`Failed to delete prescription with ID ${id}`);
            }
        }

        // Update or create prescriptions
        const prescriptionDivs = document.querySelectorAll(".prescription-edit");
        for (const div of prescriptionDivs) {
            const id = div.dataset.id;
            const prescriptionData = extractPrescriptionData(div);

            const body = {
                ...prescriptionData,
                appointmentId: parseInt(appointmentId),
            };

            const method = id ? "PUT" : "POST";
            const endpoint = id ? `/api/prescriptions/${id}` : "/api/prescriptions";

            const response = await safeFetch(endpoint, method, body);

            if (!response.ok) {
                const data = await response.json();
                const errorMessage = data.message || `Failed to save prescription: ${prescriptionData.name}`;
                throw new Error(errorMessage);
            }
        }
    }
}

// Export constants for use in other files
export {REQUEST_TYPES};
