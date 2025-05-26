console.log("Welcome to the doctors page");

document.addEventListener("DOMContentLoaded", () => {
    const deleteButtons = document.querySelectorAll(".deleteDoctor");
    deleteButtons.forEach(button => {
        button.addEventListener("click", handleDelete);
    });
});

function handleDelete(e) {
    e.preventDefault();

    if (!confirm("Are you sure you want to delete this doctor?")) return;

    const id = e.target.dataset.id;

    fetch(`/api/doctors/${id}`, {
        method: "DELETE"
    })
        .then(async response => {
            if (!response.ok) {
                // Try to parse error message from response body
                const errorText = await response.text();
                throw new Error(`Server error: ${response.status} ${response.statusText}\n${errorText}`);
            }
        })
        .then(() => {
            alert(`Doctor with ID ${id} deleted successfully`);
            const row = e.target.closest("tr"); // grabs the entire <tr>
            row?.remove(); // safe removal
        })
        .catch(err => {
            console.error("Failed to delete doctor:", err);
            alert("Failed to delete doctor. Please check the console for details.");
        });
}
