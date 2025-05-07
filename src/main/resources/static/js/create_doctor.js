console.log("Welcome to the doctor page");


document.getElementById('createDoctorForm').addEventListener('submit', async function (e) {
    e.preventDefault();

    const form = e.target;
    const formData = new FormData(form);

    // Convert FormData to plain object
    const data = Object.fromEntries(formData.entries());

    try {
        const response = await fetch('/api/doctors', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Accept': 'application/json'
            },
            body: JSON.stringify(data)
        });

        if (!response.ok) {
            const errorData = await response.json();
            console.error('Error:', errorData);
            alert('Failed to create doctor: ' + (errorData.message || response.statusText));
        } else {
            const result = await response.json();
            console.log('Success:', result);
            alert('Doctor created successfully!');
            form.reset(); // Reset form fields
            window.location.href = '/doctors'; // Redirect to the doctors page
        }
    } catch (error) {
        console.error('Network error:', error);
        alert('A network error occurred. Please try again.');
    }
});