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

export async function safeFetch(url, options = {}) {
    const response = await fetch(url, options);
    if (response.status === 403) {
        window.location.href = '/access-denied';
        return Promise.reject(new Error('Access denied'));
    }
    return response;
}

export function getUrlParameter(name) {
    const urlParams = new URLSearchParams(window.location.search);
    return parseInt(urlParams.get(name)) || null;
}