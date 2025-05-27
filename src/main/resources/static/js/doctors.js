import {safeFetch} from "./tools.js";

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

    safeFetch(`/api/doctors/${id}`, "DELETE")
        .then((response) => {
            if (response.ok) {
                alert(`Doctor with ID ${id} deleted successfully`);
                const row = e.target.closest("tr"); // grabs the entire <tr>
                row?.remove(); // safe removal
                window.location.reload();
            } else {
                alert("Failed to delete doctor. Please try again.");
            }
        })
        .catch(err => {
            console.error("Failed to delete doctor:", err);
            alert("Failed to delete doctor. Please check the console for details.");
        });
}
