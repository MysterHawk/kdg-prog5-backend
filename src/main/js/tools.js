import {csrfHeaderName, csrfToken} from "./csrf.js";
import axios from 'axios';
import axiosRetry from 'axios-retry';

export function formatDate(date, withTime = true) {
    const day = String(date.getDate()).padStart(2, "0");
    const month = String(date.getMonth() + 1).padStart(2, "0");
    const year = date.getFullYear();

    if (withTime) {
        const hours = String(date.getHours()).padStart(2, "0");
        const minutes = String(date.getMinutes()).padStart(2, "0");
        return `${day}-${month}-${year} at ${hours}:${minutes}`;
    } else {
        return `${day}-${month}-${year}`;
    }
}

export function formatDateForBackend(date) {
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, "0");
    const day = String(date.getDate()).padStart(2, "0");
    const hours = String(date.getHours()).padStart(2, "0");
    const minutes = String(date.getMinutes()).padStart(2, "0");
    const seconds = String(date.getSeconds()).padStart(2, "0");

    return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`;
}

// Helper function to create axios instance with retry configuration
function createAxiosInstanceWithRetry() {
    const axiosInstance = axios.create();

    axiosRetry(axiosInstance, {
        retries: 3,
        retryDelay: axiosRetry.exponentialDelay,
        retryCondition: (error) => {
            return axiosRetry.isNetworkOrIdempotentRequestError(error) ||
                error.code === 'ECONNABORTED' ||
                (error.response && error.response.status >= 500);
        },
        onRetry: (retryCount, error, requestConfig) => {
            console.warn(`Retrying request to ${requestConfig.url} (attempt ${retryCount})`);
        }
    });

    return axiosInstance;
}

// Helper function to build axios configuration
function buildAxiosConfig(url, method, body, additionalOptions) {
    const config = {
        method: method.toLowerCase(),
        url,
        headers: {
            'Accept': 'application/json',
            ...additionalOptions.headers,
        },
        data: body,
        timeout: 30000,
        validateStatus: (status) => status < 400 || status === 403,
        maxRedirects: 5,
        responseType: 'json',
        transformResponse: [
            function (data) {
                if (typeof data === 'string' && data.length > 0) {
                    return JSON.parse(data);
                }
                return data;
            }
        ],
        ...additionalOptions,
    };

    // Add CSRF header for non-GET requests
    if (method.toUpperCase() !== "GET") {
        config.headers[csrfHeaderName] = csrfToken;
    }

    return config;
}

// Helper function to handle GET response
function handleGetResponse(response, method) {
    if (method.toUpperCase() === "GET") {
        if (response.status === 204) {
            return null;
        }
        return response.data;
    }
    return null;
}

// Helper function to create fetch-like response object
function createFetchLikeResponse(response) {
    return {
        ok: response.status >= 200 && response.status < 300,
        status: response.status,
        statusText: response.statusText,
        headers: new Headers(response.headers),
        json: async () => response.data,
        text: async () => typeof response.data === 'string' ? response.data : JSON.stringify(response.data),
        blob: async () => response.data,
        arrayBuffer: async () => response.data,
        clone: function() { return this; }
    };
}

// Helper function to handle axios errors
function handleAxiosError(error, url, config) {
    if (error.code === 'ECONNABORTED') {
        throw new Error(`Request timeout after ${config.timeout}ms for ${url}`);
    }

    if (error.code === 'ERR_NETWORK') {
        throw new Error(`Network error when accessing ${url}`);
    }

    if (error.response?.status === 403) {
        window.location.href = "/access-denied";
        return Promise.reject(new Error(`Access denied for ${url}`));
    }

    if (error.response) {
        const errorMessage = error.response.data?.message || error.response.statusText;
        throw new Error(`HTTP ${error.response.status}: ${errorMessage} for ${url}`);
    } else if (error.request) {
        throw new Error(`No response received for ${url}`);
    } else {
        throw new Error(`Request error: ${error.message}`);
    }
}

// Main function with reduced complexity
export async function safeFetch(url, method = "GET", body = null, additionalOptions = {}) {
    const axiosInstance = createAxiosInstanceWithRetry();
    const config = buildAxiosConfig(url, method, body, additionalOptions);

    try {
        const response = await axiosInstance(config);

        // Handle GET requests
        const getResult = handleGetResponse(response, method);
        if (getResult !== null || method.toUpperCase() === "GET") {
            return getResult;
        }

        // Return fetch-like response for non-GET requests
        return createFetchLikeResponse(response);

    } catch (error) {
        await handleAxiosError(error, url, config);
    }
}

export function getUrlParameter(name) {
    const urlParams = new URLSearchParams(window.location.search);
    return parseInt(urlParams.get(name)) || null;
}

// Function to get the logged-in user's role from the navbar text
// Assumes the role is displayed in the format "Logged in as ... (ROLE_PATIENT
export function getLoggedUserRole() {
    // Use optional chaining to get the navbar text
    const text = document.querySelector(".navbar-text")?.textContent;
    if (!text) return null;

    // Use RegExp.exec() instead of String.match()
    const regex = /\(ROLE_(\w+)\)/;
    const match = regex.exec(text);

    const role = match?.[1]?.toLowerCase();
    return ["admin", "doctor", "patient"].includes(role) ? role : null;
}
