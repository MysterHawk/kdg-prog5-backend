import {csrfHeaderName, csrfToken} from "./csrf.js";

export function formatDate(date, withTime = true) {
    const day = String(date.getDate()).padStart(2, '0');
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const year = date.getFullYear();

    if (withTime) {
        const hours = String(date.getHours()).padStart(2, '0');
        const minutes = String(date.getMinutes()).padStart(2, '0');
        return `${day}-${month}-${year} at ${hours}:${minutes}`;
    }
    else{
        return `${day}-${month}-${year}`;
    }

}

export function formatDateForBackend(date) {
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    const hours = String(date.getHours()).padStart(2, '0');
    const minutes = String(date.getMinutes()).padStart(2, '0');
    const seconds = String(date.getSeconds()).padStart(2, '0');

    return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`;
}

export async function safeFetch(url, method = 'GET', body = null, additionalOptions = {}) {
    // Build the fetch options
    const enhancedOptions = {
        method,
        ...additionalOptions,
        headers: {
            ...additionalOptions.headers,
        }
    };

    // Add CSRF header only if the method is not GET
    if (method.toUpperCase() !== 'GET') {
        enhancedOptions.headers[csrfHeaderName] = csrfToken;
    }

    // Add body if provided and stringify if it's an object
    if (body !== null && !(body instanceof FormData) && !(body instanceof Blob)) {
        if (typeof body === 'object') {
            enhancedOptions.body = JSON.stringify(body);
            // Add Content-Type header for JSON
            enhancedOptions.headers['Content-Type'] = 'application/json';
        } else {
            enhancedOptions.body = body;
        }
    }

    // Add Accept header for JSON responses (safer to always include)
    enhancedOptions.headers['Accept'] = 'application/json';

    // redirect to access denied page if 403 status code is returned
    const response = await fetch(url, enhancedOptions);
    if (response.status === 403) {
        window.location.href = '/access-denied';
        return Promise.reject(new Error(`Access denied for ${url}`));
    }

    // For GET requests, handle 204 and non-ok + parse JSON automatically
    if (method.toUpperCase() === 'GET') {
        if (response.status === 204) {
            // No content, return null or empty array, whichever fits your API best
            return null;
        }
        if (!response.ok) {
            // Try to get error text for better error messages
            const errorText = await response.text();
            throw new Error(`Fetch error: ${response.status} ${errorText}`);
        }
        // Return parsed JSON
        return response.json();
    }

    return response;
}

export function getUrlParameter(name) {
    const urlParams = new URLSearchParams(window.location.search);
    return parseInt(urlParams.get(name)) || null;
}

// Function to get the logged-in user's role from the navbar text
// Assumes the role is displayed in the format "Logged in as ... (ROLE_PATIENT
export function getLoggedUserRole() {
    // Use optional chaining to get the navbar text
    const text = document.querySelector('.navbar-text')?.textContent;
    if (!text) return null;

    // Use RegExp.exec() instead of String.match()
    const regex = /\(ROLE_(\w+)\)/;
    const match = regex.exec(text);

    const role = match?.[1]?.toLowerCase();
    return ['admin', 'doctor', 'patient'].includes(role) ? role : null;
}