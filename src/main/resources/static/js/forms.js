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
    fetch(`/api/${entityType}s/${entityId}`, {
        method: "GET",
        headers: {
            "Content-Type": "application/json",
            "Accept": "application/json"
        }
    })
        .then(response => response.json())
        .then(data => {
            for (const key in fields) {
                if (fields[key]) {
                    fields[key].value = data[key];
                    initialData[key] = data[key];
                }
            }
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
            alert("No changes detected.");
            return;
        }

        fetch(`/api/${entityType}s/${entityId}`, {
            method: "PATCH",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(updatedData)
        })
            .then(response => {
                if (response.ok) {
                    alert(`${entityType} updated successfully!`);
                    window.location.href = "/";
                } else {
                    alert(`Failed to update ${entityType}.`);
                }
            })
            .catch(error => {
                console.error("Error during update:", error);
                alert(`An error occurred while updating the ${entityType}.`);
            });
    });
}
