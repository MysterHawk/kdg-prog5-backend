import {formatDateForBackend} from "./tools.js";

console.log("Welcome in the create appointment page");

const form = document.getElementById('createAppointmentForm');
const patientSelect = document.getElementById('patientId');
const doctorSelect = document.getElementById('doctorId');

form.addEventListener('submit', function (event){
    event.preventDefault();
    console.log("Form submitted");
    const formData = new FormData(form);
    const data = Object.fromEntries(formData.entries());

    // Fix date format
    if (data.dateAppointment) {
        const original = new Date(data.dateAppointment);
        data.dateAppointment = formatDateForBackend(original);
    }

    fetch("/api/appointments",{
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            'Accept': 'application/json'
        },
        body: JSON.stringify(data)
    }).then(response =>{
        if(response.ok){
            alert("Appointment created successfully");
            window.location.href = "/appointments";
        }else{
            alert("Failed to create appointment");
            console.log(response);
        }
    })
})

// Fetch and fill function
function fetchAndStore(url, selectElement, itemKey = 'name', idKey = 'id') {
    fetch(url, {
        method: 'GET',
        headers: {
            'Content-Type': 'application/json',
            'Accept': 'application/json'
        },
        credentials: 'include' // Ensures cookies are sent
    })
        .then(response => {
            if (!response.ok) throw new Error(`HTTP error! status: ${response.status}`);
            return response.json();
        })
        .then(data => {
            // Clear and populate select element
            selectElement.innerHTML = '';
            data.forEach(item => {
                const option = document.createElement('option');
                option.value = item[idKey];
                option.textContent = item[itemKey];
                selectElement.appendChild(option);
            });
        })
        .catch(err => console.error(`Error fetching from ${url}:`, err));
}

fetchAndStore('/api/doctors', doctorSelect);
fetchAndStore('/api/patients', patientSelect);

document.addEventListener('DOMContentLoaded', () => {
    document.getElementById('addPrescriptionBtn').addEventListener('click', addPrescription);
});

let prescriptionIndex = 0;

function addPrescription() {
    const container = document.getElementById('prescriptionsContainer');

    const wrapper = document.createElement('div');
    wrapper.className = 'prescription-item border p-3 mb-3';
    wrapper.dataset.index = prescriptionIndex;

    wrapper.innerHTML = `
    <div class="row g-3">
      <div class="col-md-3">
        <label class="form-label">Name</label>
        <input type="text" name="prescriptions[${prescriptionIndex}].name" class="form-control" required />
      </div>
      <div class="col-md-2">
        <label class="form-label">Quantity</label>
        <input type="number" name="prescriptions[${prescriptionIndex}].quantity" class="form-control" min="1" required />
      </div>
      <div class="col-md-4">
        <label class="form-label">Description</label>
        <input type="text" name="prescriptions[${prescriptionIndex}].description" class="form-control" required />
      </div>
      <div class="col-md-3">
        <label class="form-label">Type</label>
        <select name="prescriptions[${prescriptionIndex}].prescriptionType" class="form-select" required>
          <option value="" disabled selected>-- Select Type --</option>
          <option value="MEDICATION">MEDICATION</option>
          <option value="THERAPY">THERAPY</option>
          <option value="DIET">DIET</option>
          <option value="LAB_TEST">LAB_TEST</option>
          <option value="REFILL">REFILL</option>
          <option value="MEDICAL_LEAVE">MEDICAL_LEAVE</option>
          <option value="OTHER">OTHER</option>
        </select>
      </div>
    </div>
    <div class="mt-2 text-end">
      <button type="button" class="btn btn-danger btn-sm remove-prescription-btn">❌ Remove</button>
    </div>
  `;

    container.appendChild(wrapper);
    prescriptionIndex++;
}

// Use event delegation for remove buttons:
document.addEventListener('click', (event) => {
    if (event.target.classList.contains('remove-prescription-btn')) {
        const item = event.target.closest('.prescription-item');
        if (item) item.remove();
    }
});
