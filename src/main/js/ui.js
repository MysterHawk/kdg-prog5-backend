// Install: npm install sweetalert2
import Swal from 'sweetalert2';

// Smart alert categorization function
function categorizeAlert(message) {
    const lowerMessage = message.toLowerCase();

    // Success indicators
    const successKeywords = [
        'successfully', 'success', 'created successfully', 'updated successfully',
        'deleted successfully', '✅', 'completed'
    ];

    // Error indicators
    const errorKeywords = [
        'failed', 'error', 'an error occurred', 'network error', 'please try again',
        'please refresh', 'please check', 'user-error', 'must be logged in',
        'no changes detected'
    ];

    // Check for success patterns
    if (successKeywords.some(keyword => lowerMessage.includes(keyword))) {
        return 'success';
    }

    // Check for error patterns
    if (errorKeywords.some(keyword => lowerMessage.includes(keyword))) {
        return 'error';
    }

    // Default to info for neutral messages
    return 'info';
}

// Enhanced alert replacement with automatic categorization
export async function alertAsync(message) {
    const category = categorizeAlert(message);

    const config = {
        success: {
            icon: 'success',
            title: 'Success!',
            text: message,
            confirmButtonColor: '#28a745',
            showCloseButton: true
        },
        error: {
            icon: 'error',
            title: 'Error',
            text: message,
            confirmButtonColor: '#dc3545',
            showCloseButton: true
        },
        info: {
            icon: 'info',
            title: 'Information',
            text: message,
            confirmButtonColor: '#007bff'
        }
    };

    // Always return the Promise from SweetAlert2
    return Swal.fire(config[category]);
};

// Override confirm for consistency
export async function confirmAsync(message) {
    const result = await Swal.fire({
        title: 'Confirm',
        text: message,
        icon: 'question',
        showCancelButton: true,
        confirmButtonColor: '#007bff',
        cancelButtonColor: '#6c757d',
        confirmButtonText: 'Yes',
        cancelButtonText: 'No'
    });
    return result.isConfirmed;
}

export function removeRowTable(e){
    const row = e.target.closest("tr"); // grabs the entire <tr>
    row?.remove(); // safe removal
}