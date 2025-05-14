console.log("Welcome to the patient page")

const cells = {
    patientId: document.getElementById('patientId'),
    patientName: document.getElementById('patientName'),
    patientSurname: document.getElementById('patientSurname'),
    patientEmail: document.getElementById('patientEmail'),
    patientGender: document.getElementById('patientGender'),
    patientBirthDate: document.getElementById('patientBirthDate')
};
const saveChangesButton = document.getElementById('saveChangesButton');

// Original values stored to compare with user changes
const originalData = {
    id: cells.patientId.innerText,
    name: cells.patientName.innerText,
    surname: cells.patientSurname.innerText,
    email: cells.patientEmail.innerText,
    gender: cells.patientGender.innerText,
    birthDate: cells.patientBirthDate.innerText
};

// Function to update the background color of the cell and enable the save button
function updateTableCell(id, value, originalValue) {
    const cell = cells[id];
    if (value !== originalValue) {
        cell.classList='bg-info';
    } else {
        cell.classList='bg-light';
    }

    // Check if any change is detected to enable the save button
    const changesDetected = Object.keys(originalData).some(key => cells[`patient${capitalize(key)}`].innerText !== originalData[key]);
    saveChangesButton.disabled = !changesDetected;
}

// Function to capitalize the first letter of a string
function capitalize(str) {
    return str.charAt(0).toUpperCase() + str.slice(1);
}

// Add event listeners to contenteditable cells
Object.keys(cells).forEach(key => {
    if (key !== 'patientId') { // ID field should not be editable
        cells[key].addEventListener('input', function () {
            updateTableCell(key, this.innerText, originalData[key]);
        });
    }
});

function cleanString(input) {
    return input.replace(/[\n\r\t\f\v\u00A0\u2028\u2029]/g, '');
}

// Function to send the PATCH request with only updated data
saveChangesButton.addEventListener('click', function () {
    const updatedData = {};

    // Compare current values with original values
    Object.keys(originalData).forEach(key => {
        const currentValue = cells[`patient${capitalize(key)}`].innerText;
        if (currentValue !== originalData[key]) {
            updatedData[key] = cleanString(currentValue);
        }
    });

    if (Object.keys(updatedData).length > 0) {
        fetch(`/api/patients/${originalData.id}`, {
            method: 'PATCH',
            headers: {
                'Content-Type': 'application/json',
                'Accept': 'application/json'
            },
            body: JSON.stringify(updatedData)
        })
            .then(async response => {
                if (!response.ok) {
                    // Try to parse JSON error body
                    let errorData;
                    try {
                        errorData = await response.json();
                    } catch {
                        throw { message: "Unexpected error and no valid JSON response." };
                    }
                    throw errorData;
                }

                // If 204 No Content, no need to parse
                return response.status === 204 ? null : response.json();
            })
            .then(() => {
                console.log('Successfully updated');
                Object.assign(originalData, updatedData);
                saveChangesButton.disabled = true;
                document.querySelectorAll('.bg-info').forEach(cell => cell.classList="bg-light");
            })
            .catch(errorData => {
                if (errorData.errors && typeof errorData.errors === 'object') {
                    const messages = Object.entries(errorData.errors)
                        .map(([field, message]) => `${capitalize(field)}: ${message}`)
                        .join('\n');
                    alert("There were errors in your submission:\n\n" + messages);
                } else if (errorData.message) {
                    alert("Error: " + errorData.message);
                } else {
                    alert("An unexpected error occurred. Please try again.");
                }
                console.error("Validation or server error:", errorData);
            });
    }
});
