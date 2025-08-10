import {safeFetch} from "./tools.js";
import Joi from "joi";
import {alertAsync} from "./ui.js";

console.log("Welcome to the doctor page");

// Define validation schema
const doctorSchema = Joi.object({
    name: Joi.string()
        .trim()
        .min(2)
        .max(50)
        .pattern(/^[a-zA-ZÀ-ÿ\s'-]+$/)
        .required()
        .messages({
            'string.empty': 'Name is required',
            'string.min': 'Name must be at least 2 characters long',
            'string.max': 'Name cannot exceed 50 characters',
            'string.pattern.base': 'Name can only contain letters, spaces, hyphens, and apostrophes',
            'any.required': 'Name is required'
        }),

    surname: Joi.string()
        .trim()
        .min(2)
        .max(50)
        .pattern(/^[a-zA-ZÀ-ÿ\s'-]+$/)
        .required()
        .messages({
            'string.empty': 'Surname is required',
            'string.min': 'Surname must be at least 2 characters long',
            'string.max': 'Surname cannot exceed 50 characters',
            'string.pattern.base': 'Surname can only contain letters, spaces, hyphens, and apostrophes',
            'any.required': 'Surname is required'
        }),

    email: Joi.string()
        .trim()
        .email({tlds: {allow: false}})
        .required()
        .messages({
            'string.empty': 'Email is required',
            'string.email': 'Please enter a valid email address',
            'any.required': 'Email is required'
        }),

    gender: Joi.string()
        .valid('MALE', 'FEMALE', 'OTHER')
        .required()
        .messages({
            'any.only': 'Please select a valid gender',
            'any.required': 'Gender is required'
        }),

    birthDate: Joi.date()
        .max('now')
        .min(new Date('1900-01-01'))
        .required()
        .messages({
            'date.base': 'Please enter a valid birth date',
            'date.max': 'Birth date cannot be in the future',
            'date.min': 'Birth date must be after 1900',
            'any.required': 'Birth date is required'
        })
});

// Function to display validation errors
function displayValidationErrors(errors) {
    // Clear previous error messages
    clearValidationErrors();

    errors.forEach(error => {
        const field = error.path[0];
        const input = document.getElementById(field);
        const errorMessage = error.message;

        if (input) {
            // Add error class to input
            input.classList.add('is-invalid');

            // Create error message element
            const errorDiv = document.createElement('div');
            errorDiv.className = 'invalid-feedback';
            errorDiv.textContent = errorMessage;
            errorDiv.setAttribute('data-validation-error', field);

            // Insert error message after the input
            input.parentNode.insertBefore(errorDiv, input.nextSibling);
        }
    });
}

// Function to clear validation errors
function clearValidationErrors() {
    // Remove error classes
    document.querySelectorAll('.is-invalid').forEach(input => {
        input.classList.remove('is-invalid');
    });

    // Remove error messages
    document.querySelectorAll('[data-validation-error]').forEach(errorDiv => {
        errorDiv.remove();
    });
}

// Function to validate individual field (for real-time validation)
function validateField(fieldName, value) {
    const fieldSchema = doctorSchema.extract(fieldName);
    const {error} = fieldSchema.validate(value);

    const input = document.getElementById(fieldName);
    const existingError = document.querySelector(`[data-validation-error="${fieldName}"]`);

    if (error) {
        input.classList.add('is-invalid');

        if (!existingError) {
            const errorDiv = document.createElement('div');
            errorDiv.className = 'invalid-feedback';
            errorDiv.textContent = error.details[0].message;
            errorDiv.setAttribute('data-validation-error', fieldName);
            input.parentNode.insertBefore(errorDiv, input.nextSibling);
        } else {
            existingError.textContent = error.details[0].message;
        }
    } else {
        input.classList.remove('is-invalid');
        if (existingError) {
            existingError.remove();
        }
    }
}

// Add real-time validation listeners
document.addEventListener('DOMContentLoaded', function () {
    // Add blur event listeners for real-time validation
    ['name', 'surname', 'email', 'gender', 'birthDate'].forEach(fieldName => {
        const field = document.getElementById(fieldName);
        if (field) {
            field.addEventListener('blur', function () {
                validateField(fieldName, this.value);
            });

            // Also validate on input for immediate feedback (except for date)
            if (fieldName !== 'birthDate') {
                field.addEventListener('input', function () {
                    // Clear error on input to provide immediate positive feedback
                    if (this.classList.contains('is-invalid')) {
                        validateField(fieldName, this.value);
                    }
                });
            }
        }
    });
});

document.getElementById("createDoctorForm").addEventListener("submit", async function (e) {
    e.preventDefault();

    const form = e.target;
    const formData = new FormData(form);

    // Convert FormData to plain object
    const data = Object.fromEntries(formData.entries());

    // Validate data with Joi
    const {error, value} = doctorSchema.validate(data, {
        abortEarly: false,
        stripUnknown: true
    });

    if (error) {
        console.log("Validation errors:", error.details);
        displayValidationErrors(error.details);

        // Focus on first invalid field
        const firstErrorField = error.details[0].path[0];
        const firstInput = document.getElementById(firstErrorField);
        if (firstInput) {
            firstInput.focus();
        }

        return; // Stop form submission
    }

    // Clear any existing validation errors
    clearValidationErrors();

    // Format the birthDate to YYYY-MM-DD for the API
    const apiData = {
        ...value,
        birthDate: value.birthDate.toISOString().split('T')[0]
    };

    try {
        const response = await safeFetch("/api/doctors", "POST", apiData);

        if (!response.ok) {
            const errorData = await response.json();
            console.error("Error:", errorData);
            await alertAsync("Failed to create doctor: " + (errorData.message || response.statusText));
        } else {
            const result = await response.json();
            console.log("Success:", result);
            alertAsync("Doctor created successfully!").then(() => {
                form.reset(); // Reset form fields
                clearValidationErrors(); // Clear any validation styling
                window.location.href = "/doctors"; // Redirect to the doctors page
            });
        }
    } catch (error) {
        console.error("Network error:", error);
        await alertAsync("A network error occurred. Please try again.");
    }
});