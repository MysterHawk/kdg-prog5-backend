import {safeFetch} from "./tools.js";
import {alertAsync, confirmAsync} from "./ui.js";

console.log("Welcome to the patients page");

document.addEventListener("DOMContentLoaded", () => {
    const deleteButtons = document.querySelectorAll(".deletePatient");
    deleteButtons.forEach(button => {
        button.addEventListener("click", handleDelete);
    });
});

async function handleDelete(e) {
    e.preventDefault();

    if (!await confirmAsync("Are you sure you want to delete this patient?")) return;

    const id = e.target.dataset.id;

    safeFetch(`/api/patients/${id}`, "DELETE").then(async response => {
        if (response.ok) {
            alertAsync(`Patient with ID ${id} deleted successfully`).then(() => {
                const row = e.target.closest("tr"); // grabs the entire <tr>
                row?.remove(); // safe removal
                window.location.reload();
            });
        } else {
            await alertAsync("Failed to delete patient!");
            console.log("Failed to delete patient:", response.statusText);
        }
    }).catch(err => {
        console.error("Failed to delete patient:", err);
        alertAsync("Failed to delete patient. Please check the console for details.");
    });
}
