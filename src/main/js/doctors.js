import {safeFetch} from "./tools.js";
import {alertAsync, confirmAsync} from "./ui.js";

console.log("Welcome to the doctors page");

document.addEventListener("DOMContentLoaded", () => {
    const deleteButtons = document.querySelectorAll(".deleteDoctor");
    deleteButtons.forEach(button => {
        button.addEventListener("click", handleDelete);
    });
});

async function handleDelete(e) {
    e.preventDefault();

    if (!await confirmAsync("Are you sure you want to delete this doctor?")) return;

    const id = e.target.dataset.id;

    safeFetch(`/api/doctors/${id}`, "DELETE")
        .then((response) => {
            if (response.ok) {
                alertAsync(`Doctor with ID ${id} deleted successfully`).then(() => {
                    const row = e.target.closest("tr"); // grabs the entire <tr>
                    row?.remove(); // safe removal
                    window.location.reload();
                });
            } else {
                alertAsync("Failed to delete doctor!");
                console.log("Failed to delete doctor:", response.statusText);
            }
        })
        .catch(err => {
            console.error("Failed to delete doctor:", err);
            alertAsync("Failed to delete doctor. Please check the console for details.");
        });
}
