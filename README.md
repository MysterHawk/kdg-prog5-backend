# Programming 5 project
## Made by: Antonio Gagliarducci
## Student n. 0159554–86
## Class ACS201
## Academic year 2024–2025

### Description:

This is a simple Spring Boot project that uses Spring Data JPA to interact with a Postgresql database.

Essentially, it is a Healthcare management system, where you can manage patients, doctors, appointments, and prescriptions.

### Schema of the entities:

![Schema](img/schema-entities.png)

- **Patient**: A patient is a person who is registered in the system.
- **Doctor**: A doctor is a person in the system who can add new patients and create new appointments and prescriptions.
- **Appointment**: An appointment is a meeting between a patient and a doctor, it is scheduled, and it has linked a list of prescriptions.
- **Prescription**: A prescription is a document that a doctor writes for a patient for their therapy.

A prescription can be of various types, including medication, therapy, diet, lab test, refill, or medical leave.

### Relationships:

- A patient can have multiple appointments (1-N).
- A doctor can have multiple appointments (1-N).
- An appointment can have multiple prescriptions (1-N).

Fundamentally, the appointment entity is the Many-to-Many relationship between patient and doctor.

---
# **Note all the PATCH calls documented here have inside the JSON all the elements, but they are all optional**

(you can see this happening more after week 2)
---


## Week 2:

- **Searching Appointment (OK):**

Searches for appointments by patient name, surname, email, doctor name/surname/email, date of appointment (dd-MM-yyyy, yyyy, HH24:MI), or location.

(in this case the name of the patient is david)

The outcome of this request depends on your role:
- If you're logged in as a patient, you will only receive your own appointments.
- If you're logged in as a doctor or administrator, you will see all appointments.

```bash
GET http://localhost:8081/api/appointments?searchTerm=david
Accept: application/json
```

- _Response:_

```bash
HTTP/1.1 200
Content-Type: application/json
```

```json
[
{
    "id": 2,
    "doctor": {
      "id": 2,
      "name": "Sarah",
      "surname": "Smith",
      "email": "sarah.smith@example.com",
      "gender": "FEMALE",
      "birthDate": "1975-06-17T23:00:00.000+00:00"
    },
    "patient": {
      "id": 2,
      "name": "David",
      "surname": "Lee",
      "email": "david.lee@example.com",
      "gender": "MALE",
      "birthDate": "1993-04-24T22:00:00.000+00:00"
    },
    "prescriptions": [
      {
        "id": 2,
        "name": "Diet Plan",
        "quantity": 5,
        "description": "Follow the diet plan provided, daily, vegetables and fruits 3 times a day",
        "prescriptionType": "DIET"
      }
    ],
"dateAppointment": "2023-10-20T14:30:00",
"location": "Room 202"
}
]
```

- **Search for appointment (204 not found)**:

```bash
GET http://localhost:8081/api/appointments?searchTerm=asd
Accept: application/json
```

- _Response:_

```bash
HTTP/1.1 204
```

```bash
<Response body is empty>
```

- **Get a doctor by id (OK):**

```bash
GET http://localhost:8081/api/doctors/1
Accept: application/json
```

- _Response:_

```bash
HTTP/1.1 200
Content-Type: application/json
```

```json
{
  "id": 1,
  "name": "Emily",
  "surname": "Johnson",
  "email": "emily.johnson@example.com",
  "gender": "FEMALE",
  "birthDate": "1978-09-22T22:00:00.000+00:00"
}
```

- **Get a doctor by id (404 not found):**

```bash
GET http://localhost:8081/api/doctors/45
Accept: application/json
```

- _Response:_

```bash
HTTP/1.1 404
```

```json
{
  "message": "Doctor with ID 45 was not found"
}
```

- **Delete an appointment (OK):**

```bash
DELETE http://localhost:8081/api/appointments/1
```

- _Response:_

```bash
HTTP/1.1 204
```

```bash
<Response body is empty>
```

- **Delete an appointment (404 not found):**

```bash
DELETE http://localhost:8081/api/appointments/45
```

- _Response:_

```bash
HTTP/1.1 404
```

```json
{
  "message": "Appointment with ID 45 was not found"
}
```

## Week 3

- **Create a doctor (OK)**

```bash
POST http://localhost:8081/api/doctors
Content-Type: application/json
Accept: application/json
```

```json
{
    "name": "John",
    "surname": "Doe",
    "email": "john.doe@mail.com",
    "gender": "MALE",
    "birthDate": "1990-01-01"
}
```

- _Response:_

```bash
HTTP/1.1 201
Content-Type: application/json
```

```json
{
  "id": 4,
  "name": "John",
  "surname": "Doe",
  "email": "john.doe@mail.com",
  "gender": "MALE",
  "birthDate": "1990-01-01"
}
```
- **Create a doctor (409 conflict on email)**

```bash
POST http://localhost:8081/api/doctors
Content-Type: application/json
Accept: application/json
Cookie: JSESSIONID={{spring_cookie}}
```

```json
{
  "name": "John",
  "surname": "Doe",
  "email": "emily.johnson@example.com",
  "gender": "MALE",
  "birthDate": "1990-01-01"
}
```

- _Response:_

```bash 
HTTP/1.1 409
Content-Type: application/json
```

```json
{
  "message": "A doctor with email 'emily.johnson@example.com' already exists."
}
```

- **Create a doctor (400 user error):**

```bash
POST http://localhost:8081/api/doctors
Content-Type: application/json
Accept: application/json
```

```json
{
  "name": "",
  "surname": "",
  "email": "@",
  "birthDate": "20",
  "gender": "asd"
}
```

- _Response:_

```bash
HTTP/1.1 400
Content-Type: application/json
```

```json
{
  "errors": {
    "gender": "Gender must be MALE, FEMALE or OTHER",
    "surname": "Surname is mandatory",
    "name": "Name is mandatory",
    "birthDate": "Birth date must be in format yyyy-MM-dd",
    "email": "Email should be valid"
  }
}
```

- **Update a patient (OK):**

```bash
PATCH http://localhost:8081/api/patients/1
Content-Type: application/json
Accept: application/json
```

```json
{
  "name": "Matilda",
  "gender": "OTHER"
}
```

- _Response:_

```bash
HTTP/1.1 204
```

```
<Response body is empty>
```

- **Update a patient (409 conflict on email):**

```bash
PATCH http://localhost:8081/api/patients/1
Content-Type: application/json
Accept: application/json
Cookie: JSESSIONID={{spring_cookie}}
```

```json
{
  "name": "Matilda",
  "gender": "OTHER",
  "email": "david.lee@example.com"
}
```

- _Response:_

```bash
HTTP/1.1 409
Content-Type: application/json
```

```json
{
  "message": "A patient with email 'david.lee@example.com' already exists."
}
```

- **Update a patient (404 patient not found):**

```bash
PATCH http://localhost:8081/api/patients/45
Content-Type: application/json
Accept: application/json
Cookie: JSESSIONID={{spring_cookie}}
```

```json
{
  "name": "test",
  "surname": "test",
  "email": "test@test.com",
  "gender": "OTHER",
  "birthDate": "2024-01-01"
}
```

- _Response:_

```bash
HTTP/1.1 404 
Content-Type: application/json
```

```json
{
  "message": "Patient with ID 45 was not found"
}
```

- **Update a patient (400 error):**

```bash
PATCH http://localhost:8081/api/patients/1
Content-Type: application/json
Accept: application/json
```

```json
{
  "name": "",
  "surname": "",
  "email": "asd",
  "gender": "asd",
  "birthDate": "2026"
}
```

- _Response:_

```bash
HTTP/1.1 400
Content-Type: application/json
```

```json
{
  "errors": {
      "gender": "Gender must be MALE, FEMALE or OTHER",
      "surname": "Name must not be blank",
      "name": "Name must not be blank",
      "birthDate": "Birth date must be in format yyyy-MM-dd",
      "email": "Email should be valid"
    }
  }
```

## Week 4

### List of users:

- **username**: sarah_connor **password**: admin
- **username**: emily_johnson **password**: doctor
- **username**: david_lee **password**: patient

### Hyperlinks:

- Pages accessible by everyone: 
    - [Home page](http://localhost:8081/)
    - [Doctors page](http://localhost:8081/doctors)
    - [Register page](http://localhost:8081/register)
    - [Login page](http://localhost:8081/login)
- Pages that require authentication:
    - [New doctor page](http://localhost:8081/doctors/new)
    - [Doctor page](http://localhost:8081/doctors/1)
    - [Patients page](http://localhost:8081/patients)
    - [Patient page](http://localhost:8081/patients/1)
    - [New patient page](http://localhost:8081/patients/new)
    - [Appointments page](http://localhost:8081/appointments)
    - [Appointment page](http://localhost:8081/appointments/1)
    - [New appointment page](http://localhost:8081/appointments/new)
    - [Update profile page for doctor](http://localhost:8081/doctors/update)
       - this page is for the logged-in user that is a doctor 
    - [Update profile page for patient](http://localhost:8081/patients/update)
       - this page is for the logged-in user that is a patient
    - [Edit page for patient](http://localhost:8081/patients/edit/1)
       - this page for admin/doctor usage to edit patient
    - [Edit page for doctor](http://localhost:8081/doctors/edit/1)
       - this page for admin usage to edit doctor
    - [Edit page for appointment](http://localhost:8081/appointments/edit/1)
       - this page is for admin/doctor usage to edit appointment

I have also created the rest end points missing for Appointments/Doctors/Patients/Prescriptions:

- **Get all doctors (OK):**

```bash
GET http://localhost:8081/api/doctors
Content-Type: application/json
Accept: application/json
Cookie: JSESSIONID={{spring_cookie}}
```

- _Response:_

```bash
HTTP/1.1 200
Content-Type: application/json
```

```json
[
  {
    "id": 1,
    "name": "Emily",
    "surname": "Johnson",
    "email": "emily.johnson@example.com",
    "gender": "FEMALE",
    "birthDate": "1978-09-23"
  },
  {
    "id": 2,
    "name": "Sarah",
    "surname": "Smith",
    "email": "sarah.smith@example.com",
    "gender": "FEMALE",
    "birthDate": "1975-06-18"
  },
  {
    "id": 3,
    "name": "Alex",
    "surname": "Green",
    "email": "alex.green@example.com",
    "gender": "MALE",
    "birthDate": "1985-07-14"
  }
]
```

You could also receive a 204 No Content response if there are no doctors in the database.

```bash
HTTP/1.1 204
```

```bash
<Response body is empty>
```

- **Get all patients (OK):**

The outcome of this request depends on your role:
- If you're logged in as a patient, you will only receive your own data.
- If you're logged in as a doctor or administrator, you will receive data for all patients.

```bash
GET http://localhost:8081/api/patients
Content-Type: application/json
Accept: application/json
Cookie: JSESSIONID={{spring_cookie}}
```

- _Response:_

```bash
HTTP/1.1 200 
Content-Type: application/json
```

```json
[
  {
    "id": 1,
    "name": "Mary",
    "surname": "Brown",
    "email": "mary.brown@example.com",
    "gender": "FEMALE",
    "birthDate": "1982-11-07"
  },
  {
    "id": 2,
    "name": "David",
    "surname": "Lee",
    "email": "david.lee@example.com",
    "gender": "MALE",
    "birthDate": "1993-04-25"
  },
  {
    "id": 3,
    "name": "Michael",
    "surname": "Wilson",
    "email": "michael.wilson@example.com",
    "gender": "MALE",
    "birthDate": "1988-02-13"
  }
]
```

You could also receive a 204 No Content response if there are no patients in the database.

```bash
HTTP/1.1 204
```

```bash
<Response body is empty>
```

Or in the case if you are logged in as a patient:

```json
[
  {
    "id": 2,
    "name": "David",
    "surname": "Lee",
    "email": "david.lee@example.com",
    "gender": "MALE",
    "birthDate": "1993-04-25"
  }
]
```

- **Create an appointment (404 user error, doctor does not exist):**

```bash
POST http://localhost:8081/api/appointments
Content-Type: application/json
Accept: application/json
Cookie: JSESSIONID={{spring_cookie}}
```

```json
{
  "doctorId": 45,
  "patientId": 1,
  "prescriptionsIds": [1, 2, 3],
  "dateAppointment": "2024-01-01 10:00:00",
  "location": "test"
}
```

- _Response:_

```bash
HTTP/1.1 404 
Content-Type: application/json
```

```json
{
  "message": "Doctor with ID 45 was not found"
}
```

- **Create an appointment (404 user error, patient does not exist):**

```bash
POST http://localhost:8081/api/appointments
Content-Type: application/json
Accept: application/json
Cookie: JSESSIONID={{spring_cookie}}
```

```json
{
  "doctorId": 1,
  "patientId": 45,
  "prescriptionsIds": [1, 2, 3],
  "dateAppointment": "2024-01-01 10:00:00",
  "location": "test"
}
```

- _Response:_

```bash
HTTP/1.1 404 
Content-Type: application/json
```

```json
{
  "message": "Patient with ID 45 was not found"
}
```

- **Create an appointment (404 user error, prescription does not exist):**

```bash
POST http://localhost:8081/api/appointments
Content-Type: application/json
Accept: application/json
Cookie: JSESSIONID={{spring_cookie}}
```

```json
{
  "doctorId": 1,
  "patientId": 1,
  "prescriptionsIds": [45],
  "dateAppointment": "2024-01-01 10:00:00",
  "location": "test"
}
```

- _Response:_

```bash
HTTP/1.1 404
Content-Type: application/json
```

```json
{
  "message": "Prescription with ID 45 was not found"
}
```

- **Create an appointment (OK with empty prescriptions):**

```bash
POST http://localhost:8081/api/appointments
Content-Type: application/json
Accept: application/json
Cookie: JSESSIONID={{spring_cookie}}
```

```json
{
  "doctorId": 1,
  "patientId": 1,
  "prescriptionsIds": [],
  "dateAppointment": "2024-01-01 10:00:00",
  "location": "test"
}
```

- _Response:_

```bash
HTTP/1.1 201
Content-Type: application/json
```

```json
{
  "id": 4,
  "doctor": {
    "id": 1,
    "name": "Emily",
    "surname": "Johnson",
    "email": "emily.johnson@example.com",
    "gender": "FEMALE",
    "birthDate": "1978-09-23"
  },
  "patient": {
    "id": 1,
    "name": "Mary",
    "surname": "Brown",
    "email": "mary.brown@example.com",
    "gender": "FEMALE",
    "birthDate": "1982-11-07"
  },
  "prescriptions": [],
  "dateAppointment": "2024-01-01 10:00:00",
  "location": "test"
}
```

- **Create an appointment (OK without prescriptions):**

```bash
POST http://localhost:8081/api/appointments
Content-Type: application/json
Accept: application/json
Cookie: JSESSIONID={{spring_cookie}}
```

```json
{
  "doctorId": 1,
  "patientId": 1,
  "dateAppointment": "2024-01-01 10:00:00",
  "location": "test"
}
```

- _Response:_

```bash
HTTP/1.1 201
Content-Type: application/json
```

```json
{
  "id": 4,
  "doctor": {
    "id": 1,
    "name": "Emily",
    "surname": "Johnson",
    "email": "emily.johnson@example.com",
    "gender": "FEMALE",
    "birthDate": "1978-09-23"
  },
  "patient": {
    "id": 1,
    "name": "Mary",
    "surname": "Brown",
    "email": "mary.brown@example.com",
    "gender": "FEMALE",
    "birthDate": "1982-11-07"
  },
  "prescriptions": [],
  "dateAppointment": "2024-01-01 10:00:00",
  "location": "test"
}
```

- **Create an appointment (OK with prescriptions):**

```bash
POST http://localhost:8081/api/appointments
Content-Type: application/json
Accept: application/json
Cookie: JSESSIONID={{spring_cookie}}
```

```json
{
  "doctorId": 1,
  "patientId": 1,
  "prescriptionsIds": [1, 2, 3],
  "dateAppointment": "2024-01-01 10:00:00",
  "location": "test"
}
```

- _Response:_

```bash
HTTP/1.1 201 
Content-Type: application/json
```

```json
{
  "id": 4,
  "doctor": {
    "id": 1,
    "name": "Emily",
    "surname": "Johnson",
    "email": "emily.johnson@example.com",
    "gender": "FEMALE",
    "birthDate": "1978-09-23"
  },
  "patient": {
    "id": 1,
    "name": "Mary",
    "surname": "Brown",
    "email": "mary.brown@example.com",
    "gender": "FEMALE",
    "birthDate": "1982-11-07"
  },
  "prescriptions": [
    {
      "id": 1,
      "name": "Paracetamol",
      "quantity": 3,
      "description": "Take one tablet three times a day",
      "prescriptionType": "MEDICATION",
      "appointmentId": 4
    },
    {
      "id": 2,
      "name": "Diet Plan",
      "quantity": 5,
      "description": "Follow the diet plan provided, daily, vegetables and fruits 3 times a day",
      "prescriptionType": "DIET",
      "appointmentId": 4
    },
    {
      "id": 3,
      "name": "Ibuprofen",
      "quantity": 2,
      "description": "Take two tablets twice a day",
      "prescriptionType": "MEDICATION",
      "appointmentId": 4
    }
  ],
  "dateAppointment": "2024-01-01 10:00:00",
  "location": "test"
}
```

- **Create an appointment (409 conflict):**

(same request as before but duplicate on doctor, patient, dateAppointment, location)

```bash
POST http://localhost:8081/api/appointments
Content-Type: application/json
Accept: application/json
Cookie: JSESSIONID={{spring_cookie}}
```

```json
{
  "doctorId": 1,
  "patientId": 1,
  "prescriptionsIds": [1, 2, 3],
  "dateAppointment": "2024-01-01 10:00:00",
  "location": "test"
}
```

- _Response:_

```bash
HTTP/1.1 409
Content-Type: application/json
```

```json
{
  "message": "An appointment with the same exact data already exists."
}
```

- **Create an appointment (400 errors):**

```bash
POST http://localhost:8081/api/appointments
Content-Type: application/json
Accept: application/json
Cookie: JSESSIONID={{spring_cookie}}
```

```json
{
  "doctorId": 0,
  "patientId": 0,
  "prescriptionsIds": [0],
  "dateAppointment": "19",
  "location": ""
}
```

- _Response:_

```bash
HTTP/1.1 400
Content-Type: application/json 
```

```json
{
  "errors": {
    "dateAppointment": "Birth date must be in format yyyy-MM-dd HH:mm:ss",
    "patientId": "Patient ID must be greater than 0",
    "doctorId": "Doctor ID must be greater than 0",
    "location": "Location is required",
    "prescriptionsIds[0]": "Prescription ID must be greater than 0"
  }
}
```

- **Create a prescription (404 appointment does not exist):**

```bash
POST http://localhost:8081/api/prescriptions
Content-Type: application/json
Accept: application/json
Cookie: JSESSIONID={{spring_cookie}}
```

```json
{
  "name": "test",
  "quantity": 1,
  "description": "test",
  "prescriptionType": "MEDICATION",
  "appointmentId": 45
}
```

- _Response:_

```bash
HTTP/1.1 404 
Content-Type: application/json
```

```json
{
  "message": "Appointment with ID 45 was not found"
}
```

- **Create a prescription (OK):**

```bash
POST http://localhost:8081/api/prescriptions
Content-Type: application/json
Accept: application/json
Cookie: JSESSIONID={{spring_cookie}}
```

```json
{

  "name": "test",
  "quantity": 1,
  "description": "test",
  "prescriptionType": "MEDICATION",
  "appointmentId": 4
}
```

- _Response:_

```bash
HTTP/1.1 200
Content-Type: application/json
```

```json
{
  "id": 4,
  "name": "test",
  "quantity": 1,
  "description": "test",
  "prescriptionType": "MEDICATION",
  "appointmentId": 4
}
```

- **Create a prescription (409 conflict):**

(same as before, but there can't be a duplicate prescription for the same appointment)

```bash
POST http://localhost:8081/api/prescriptions
Content-Type: application/json
Accept: application/json
Cookie: JSESSIONID={{spring_cookie}}
```

```json
{

  "name": "test",
  "quantity": 1,
  "description": "test",
  "prescriptionType": "MEDICATION",
  "appointmentId": 4
}
```

- _Response:_

```bash
HTTP/1.1 409
Content-Type: application/json
```

```json
{
  "message": "A prescription with the same exact data already exists."
}
```

- **Create a prescription (400 errors):**

```bash
POST http://localhost:8081/api/prescriptions
Content-Type: application/json
Accept: application/json
Cookie: JSESSIONID={{spring_cookie}}
```

```json
{
  "name": "",
  "quantity": 0,
  "description": "",
  "prescriptionType": "MED",
  "appointmentId": 0
}
```

- _Response:_

```bash
HTTP/1.1 400
Content-Type: application/json
```

```json
{
  "errors": {
    "prescriptionType": "Prescription type must be one of: MEDICATION, THERAPY, DIET, LAB_TEST, REFILL, MEDICAL_LEAVE, OTHER",
    "quantity": "Quantity must be greater than 0",
    "appointmentId": "Appointment ID must be greater than 0",
    "name": "Name cannot be blank",
    "description": "Description cannot be blank"
  }
}
```

- **Delete a prescription (OK):**

```bash
DELETE http://localhost:8081/api/prescriptions/1
Content-Type: application/json
Accept: application/json
Cookie: JSESSIONID={{spring_cookie}}
```

- _Response:_

```bash
HTTP/1.1 204
```

```bash
<Response body is empty>
```

- **Delete a prescription (404):**

```bash
DELETE http://localhost:8081/api/prescriptions/45
Content-Type: application/json
Accept: application/json
Cookie: JSESSIONID={{spring_cookie}}
```

- _Response:_

```bash
HTTP/1.1 404
Content-Type: application/json
```

```json
{
  "message": "Prescription with ID 45 was not found"
}
```

- **Delete a patient (OK):**

```bash
DELETE http://localhost:8081/api/patients/1
Content-Type: application/json
Accept: application/json
Cookie: JSESSIONID={{spring_cookie}}
```

- _Response:_

```bash
HTTP/1.1 204
```

```bash
<Response body is empty>
```

- **Delete a patient (404):**

```bash
DELETE http://localhost:8081/api/patients/45
Content-Type: application/json
Accept: application/json
Cookie: JSESSIONID={{spring_cookie}}
```

- _Response:_

```bash
HTTP/1.1 404 
Content-Type: application/json
```

```json
{
  "message": "Patient with ID 45 was not found"
}
```

- **Update an appointment (404 user error, doctor does not exist):**

```bash
PATCH http://localhost:8081/api/appointments/1
Content-Type: application/json
Accept: application/json
Cookie: JSESSIONID={{spring_cookie}}
```

```json
{
  "doctorId": 45,
  "patientId": 2,
  "prescriptionsIds": [1, 2, 3],
  "dateAppointment": "2024-01-01 10:00:00",
  "location": "test"
}
```

- _Response:_

```bash
HTTP/1.1 404
Content-Type: application/json
```

```json
{
  "message": "Doctor with ID 45 was not found"
}
```

- **Update an appointment (404 user error, patient does not exist):**

```bash
PATCH http://localhost:8081/api/appointments/1
Content-Type: application/json
Accept: application/json
Cookie: JSESSIONID={{spring_cookie}}
```

```json
{
  "doctorId": 2,
  "patientId": 45,
  "prescriptionsIds": [1, 2, 3],
  "dateAppointment": "2024-01-01 10:00:00",
  "location": "test"
}
```

- _Response:_

```bash
HTTP/1.1 404
Content-Type: application/json
```

```json
{
  "message": "Patient with ID 45 was not found"
}
```

- **Update an appointment (404 prescriptions dont exist):**

```bash
PATCH http://localhost:8081/api/appointments/1
Content-Type: application/json
Accept: application/json
Cookie: JSESSIONID={{spring_cookie}}
```

```json
{
  "doctorId": 2,
  "patientId": 2,
  "prescriptionsIds": [45],
  "dateAppointment": "2024-01-01 10:00:00",
  "location": "test"
}
```

- _Response:_

```bash
HTTP/1.1 404
Content-Type: application/json
```

```json
{
  "message": "Prescription with ID 45 was not found"
}
```

- **Update an appointment (OK without prescriptions):**

```bash
PATCH http://localhost:8081/api/appointments/1
Content-Type: application/json
Accept: application/json
Cookie: JSESSIONID={{spring_cookie}}
```

```json
{
  "doctorId": 2,
  "patientId": 2,
  "dateAppointment": "2024-01-01 10:00:00",
  "location": "test"
}
```

- _Response:_

```bash
HTTP/1.1 204
Content-Type: application/json
```

```bash
<Response body is empty>
```

- **Update an appointment (OK remove previous prescriptions):**

```bash
PATCH http://localhost:8081/api/appointments/1
Content-Type: application/json
Accept: application/json
Cookie: JSESSIONID={{spring_cookie}}
```

```json
{
  "doctorId": 2,
  "patientId": 2,
  "dateAppointment": "2024-01-01 10:00:00",
  "prescriptionsIds": [],
  "location": "test"
}
```

- _Response:_

```bash
HTTP/1.1 204
Content-Type: application/json
```

```bash
<Response body is empty>
```

- **Update an appointment (OK):**

```bash
PATCH http://localhost:8081/api/appointments/1
Content-Type: application/json
Accept: application/json
Cookie: JSESSIONID={{spring_cookie}}
```

```json
{
  "doctorId": 2,
  "patientId": 2,
  "prescriptionsIds": [1, 2, 3],
  "dateAppointment": "2024-01-01 10:00:00",
  "location": "test"
}
```

- _Response:_

```bash
HTTP/1.1 204
```

```bash
<Response body is empty>
```

- **Update an appointment (409 conflict on same data):**

(same as before but now there is a duplicate of two exact appointments)

```bash
PATCH http://localhost:8081/api/appointments/1
Content-Type: application/json
Accept: application/json
Cookie: JSESSIONID={{spring_cookie}}
```

```json
{
  "doctorId": 2,
  "patientId": 2,
  "prescriptionsIds": [1, 2, 3],
  "dateAppointment": "2024-01-01 10:00:00",
  "location": "test"
}
```

- _Response:_

```bash
HTTP/1.1 409 
Content-Type: application/json
```

```bash
{
  "message": "An appointment with the same exact data already exists."
}
```

- **Update an appointment (404):**

```bash
PATCH http://localhost:8081/api/appointments/45
Content-Type: application/json
Accept: application/json
Cookie: JSESSIONID={{spring_cookie}}
```

```json
{
  "doctorId": 2,
  "patientId": 2,
  "prescriptionsIds": [1, 2, 3],
  "dateAppointment": "2024-01-01 10:00:00",
  "location": "test"
}
```

- _Response:_

```bash
HTTP/1.1 404
Content-Type: application/json
```

```json
{
  "message": "Appointment with ID 45 was not found"
}
```

- **Update an appointment (400 errors):**

```bash
PATCH http://localhost:8081/api/appointments/1
Content-Type: application/json
Accept: application/json
Cookie: JSESSIONID={{spring_cookie}}
```

```json
{
  "doctorId": 0,
  "patientId": 0,
  "prescriptionsIds": [0],
  "dateAppointment": "11",
  "location": ""
}
```

- _Response:_

```bash
HTTP/1.1 400
Content-Type: application/json
```

```json
{
  "errors": {
    "dateAppointment": "Birth date must be in format yyyy-MM-dd HH:mm:ss",
    "doctorId": "doctorId must be greater than 0",
    "patientId": "patientId must be greater than 0",
    "prescriptionsIds[0]": "Prescription ID must be greater than 0",
    "location": "Gender must not be blank"
  }
}
```

- **Create a patient (OK):**

```bash
POST http://localhost:8081/api/patients
Content-Type: application/json
Accept: application/json
Cookie: JSESSIONID={{spring_cookie}}
```

```json
{
  "name": "test",
  "surname": "test",
  "email": "test@test.com",
  "gender": "MALE",
  "birthDate": "2000-01-01"
}
```

- _Response:_

```bash
HTTP/1.1 201
Content-Type: application/json
```

```json
{
  "id": 4,
  "name": "test",
  "surname": "test",
  "email": "test@test.com",
  "gender": "MALE",
  "birthDate": "2000-01-01"
}
```

- **Create a patient (409 conflict on email):**

(same as before but now there is a duplicate on email)

```bash
POST http://localhost:8081/api/patients
Content-Type: application/json
Accept: application/json
Cookie: JSESSIONID={{spring_cookie}}
```

```json
{
  "name": "test",
  "surname": "test",
  "email": "test@test.com",
  "gender": "MALE",
  "birthDate": "2000-01-01"
}
```

- _Response:_

```bash
HTTP/1.1 409
Content-Type: application/json
```

```json
{
  "message": "A patient with email 'test@test.com' already exists."
}
```

- **Create a patient (400 errors):**

```bash
POST http://localhost:8081/api/patients
Content-Type: application/json
Accept: application/json
Cookie: JSESSIONID={{spring_cookie}}
```

```json
{
  "name": "",
  "surname": "",
  "email": "",
  "gender": "M",
  "birthDate": "21"
}
```

- _Response:_

```bash
HTTP/1.1 400
Content-Type: application/json
```

```json
{
  "errors": {
    "gender": "Gender must be MALE, FEMALE or OTHER",
    "surname": "Surname is mandatory",
    "name": "Name is mandatory",
    "birthDate": "Birth date must be in format yyyy-MM-dd",
    "email": "Email is mandatory"
  }
}
```

- **Update a doctor (OK):**

```bash
PATCH http://localhost:8081/api/doctors/1
Content-Type: application/json
Accept: application/json
Cookie: JSESSIONID={{spring_cookie}}
```

```json
{
  "name": "test",
  "surname": "test",
  "email": "test@test.com",
  "gender": "MALE",
  "birthDate": "2000-01-01"
}
```

- _Response:_

```bash
HTTP/1.1 204
```

```bash
<Response body is empty>
```

- **Update a doctor (409 conflict on email):**

```bash
PATCH http://localhost:8081/api/doctors/1
Content-Type: application/json
Accept: application/json
Cookie: JSESSIONID={{spring_cookie}}
```

```json
{
  "name": "test",
  "surname": "test",
  "email": "emily.johnson@example.com",
  "gender": "MALE",
  "birthDate": "2000-01-01"
}
```

- _Response:_

```bash
HTTP/1.1 409
Content-Type: application/json
```

```bash
{
  "message": "A doctor with email 'emily.johnson@example.com' already exists."
}
```

- **Update a doctor (404):**

```bash
PATCH http://localhost:8081/api/doctors/45
Content-Type: application/json
Accept: application/json
Cookie: JSESSIONID={{spring_cookie}}
```

```json
{
  "name": "test",
  "surname": "test",
  "email": "test@test.com",
  "gender": "MALE",
  "birthDate": "2000-01-01"
}
```

- _Response:_

```bash
HTTP/1.1 404
Content-Type: application/json 
```

```json
{
  "message": "Doctor with ID 45 was not found"
}
```

- **Update a doctor (400 errors):**

```bash
PATCH http://localhost:8081/api/doctors/1
Content-Type: application/json
Accept: application/json
Cookie: JSESSIONID={{spring_cookie}}
```

```json
{
  "name": "",
  "surname": "",
  "email": "asd",
  "gender": "M",
  "birthDate": "2"
}
```

- _Response:_

```bash
HTTP/1.1 400
Content-Type: application/json
```

```json
{
  "errors": {
    "gender": "Gender must be MALE, FEMALE or OTHER",
    "surname": "Surname must not be blank",
    "name": "Name must not be blank",
    "birthDate": "Birth date must be in format yyyy-MM-dd",
    "email": "Email should be valid"
  }
}
```

- **Delete a doctor (OK):**

```bash
DELETE http://localhost:8081/api/doctors/1
Content-Type: application/json
Accept: application/json
Cookie: JSESSIONID={{spring_cookie}}
```

- _Response:_

```bash
HTTP/1.1 204
```

```bash
<Response body is empty>
```

- **Delete a doctor (404):**

```bash
DELETE http://localhost:8081/api/doctors/45
Content-Type: application/json
Accept: application/json
Cookie: JSESSIONID={{spring_cookie}}
```

- _Response:_

```bash
HTTP/1.1 404
Content-Type: application/json 
```

```json
{
  "message": "Doctor with ID 45 was not found"
}
```

- **Get appointment by id (403 - patient cannot access other patient's appointments):**

(Here I was logged in as David Lee, it is not my appointment)
```bash
GET http://localhost:8081/api/appointments/1
Content-Type: application/json
Accept: application/json
Cookie: JSESSIONID={{spring_cookie}}
```

- _Result:

```bash
HTTP/1.1 403
Content-Type: application/json 
```

```json
{
  "message": "You are not allowed to access this appointment"
}
```


- **Get appointment by id (OK):**

```bash
GET http://localhost:8081/api/appointments/1
Content-Type: application/json
Accept: application/json
Cookie: JSESSIONID={{spring_cookie}}
```

- _Response:_

```bash
HTTP/1.1 200
Content-Type: application/json
```

```json

{
  "id": 1,
  "doctor": {
    "id": 2,
    "name": "Sarah",
    "surname": "Smith",
    "email": "sarah.smith@example.com",
    "gender": "FEMALE",
    "birthDate": "1975-06-18"
  },
  "patient": {
    "id": 2,
    "name": "David",
    "surname": "Lee",
    "email": "david.lee@example.com",
    "gender": "MALE",
    "birthDate": "1993-04-25"
  },
  "prescriptions": [
    {
      "id": 1,
      "name": "Paracetamol",
      "quantity": 3,
      "description": "Take one tablet three times a day",
      "prescriptionType": "MEDICATION",
      "appointmentId": 1
    },
    {
      "id": 2,
      "name": "Diet Plan",
      "quantity": 5,
      "description": "Follow the diet plan provided, daily, vegetables and fruits 3 times a day",
      "prescriptionType": "DIET",
      "appointmentId": 1
    },
    {
      "id": 3,
      "name": "Ibuprofen",
      "quantity": 2,
      "description": "Take two tablets twice a day",
      "prescriptionType": "MEDICATION",
      "appointmentId": 1
    }
  ],
  "dateAppointment": "2024-01-01 10:00:00",
  "location": "test"
}
```

- **Get appointment by id (404):**

```bash
GET http://localhost:8081/api/appointments/45
Content-Type: application/json
Accept: application/json
Cookie: JSESSIONID={{spring_cookie}}
```

- _Response:_

```bash
HTTP/1.1 404
Content-Type: application/json
```

```json
{
  "message": "Appointment with ID 45 was not found"
}
```

- **Get Patient by id (403 - patients cannot access this API) :**

(I was logged in as David Lee)

```bash
GET http://localhost:8081/api/patients/1
Content-Type: application/json
Accept: application/json
Cookie: JSESSIONID={{spring_cookie}}
```

- _Response:_

```bash
HTTP/1.1 403
Content-Type: application/json
```

```json
{
  "message": "Access Denied"
}
```

- **Get Patient by id (OK):**

```bash
GET http://localhost:8081/api/patients/1
Content-Type: application/json
Accept: application/json
Cookie: JSESSIONID={{spring_cookie}}
```

- _Response:_

```bash
HTTP/1.1 200
Content-Type: application/json 
```

```json
{
  "id": 1,
  "name": "Mary",
  "surname": "Brown",
  "email": "mary.brown@example.com",
  "gender": "FEMALE",
  "birthDate": "1982-11-07"
}
```

- **Get Patient by id (404):**

```bash
GET http://localhost:8081/api/patients/45
Content-Type: application/json
Accept: application/json
Cookie: JSESSIONID={{spring_cookie}}
```

- _Response:_

```bash
HTTP/1.1 404
Content-Type: application/json
```

```json
{
  "message": "Patient with ID 45 was not found"
}
```

- **Update a prescription (404 appointment doesnt exist):**

```bash
PUT http://localhost:8081/api/prescriptions/1
Content-Type: application/json
Accept: application/json
Cookie: JSESSIONID={{spring_cookie}}
```

```json
{
  "name": "test",
  "quantity": 1,
  "description": "test",
  "prescriptionType": "MEDICATION",
  "appointmentId": 45
}
```

- _Response:_

```bash
HTTP/1.1 404
Content-Type: application/json
```

```json
{
  "message": "Appointment with ID 45 was not found"
}
```

- **Update a prescription (OK):**

```bash
PUT http://localhost:8081/api/prescriptions/1
Content-Type: application/json
Accept: application/json
Cookie: JSESSIONID={{spring_cookie}}
```

```json
{
  "name": "test",
  "quantity": 1,
  "description": "test",
  "prescriptionType": "MEDICATION",
  "appointmentId": 2
}
```

- _Response:_

```bash
HTTP/1.1 204
```

```bash
<Response body is empty>
```

- **Update a prescription (409 conflict on data):**

(same as before but with a different prescription, appointments can't have duplicate prescriptions)

```bash
PUT http://localhost:8081/api/prescriptions/2
Content-Type: application/json
Accept: application/json
Cookie: JSESSIONID={{spring_cookie}}
```

```json
{
  "name": "test",
  "quantity": 1,
  "description": "test",
  "prescriptionType": "MEDICATION",
  "appointmentId": 2
}
```

- _Response:_

```bash
HTTP/1.1 409
Content-Type: application/json 
```

```bash
{
  "message": "A prescription with the same exact data already exists."
}
```

- **Update a prescription (404):**

```bash
PUT http://localhost:8081/api/prescriptions/45
Content-Type: application/json
Accept: application/json
Cookie: JSESSIONID={{spring_cookie}}
```

```json
{
  "name": "test",
  "quantity": 1,
  "description": "test",
  "prescriptionType": "MEDICATION",
  "appointmentId": 2
}
```

- _Response:_

```bash
HTTP/1.1 404
Content-Type: application/json
```

```json
{
  "message": "Prescription with ID 45 was not found"
}
```

- **Update a prescription (400 errors):**

```bash
PUT http://localhost:8081/api/prescriptions/1
Content-Type: application/json
Accept: application/json
Cookie: JSESSIONID={{spring_cookie}}
```

```json
{
  "name": "",
  "quantity": 0,
  "description": "",
  "prescriptionType": "MED",
  "appointmentId": 0
}
```

- _Response:_

```bash
HTTP/1.1 400
Content-Type: application/json
```

```json
{
  "errors": {
    "prescriptionType": "Prescription type must be one of: MEDICATION, THERAPY, DIET, LAB_TEST, REFILL, MEDICAL_LEAVE, OTHER",
    "quantity": "Quantity must be greater than 0",
    "appointmentId": "Appointment ID must be greater than 0",
    "name": "Name cannot be blank",
    "description": "Description cannot be blank"
  }
}
```

## Requirements:

- Java 21
- Docker
- Docker compose

## Build instructions:

1. Clone this repository

```angular2html
git clone https://gitlab.com/kdg-ti/programming-5/projects-24-25/acs201/antonio.gagliarducci/spring-backend.git prog5-project
cd prog5-project
```
2. Build gradle dependencies:

**Windows:**

```powershell
.\gradlew.bat build
```

**Linux/MacOS/*BSD:**
```bash
./gradlew build
```

3. Run the project

**Windows:**

```powershell
.\gradlew.bat bootRun
```

**Linux/MacOS/*BSD:**
```bash
./gradlew bootRun
```


I have added a docker compose plugin so that the database can be started automatically once you run the application.

### Folder structure
```bash
.
├── build/ # compiled classes and build artifacts
├── build.gradle # project build configuration (dependencies, plugins, tasks)
├── db-data/ # Postgresql data folder from the docker-compose
├── docker-compose.yml # docker compose file to initialize db
├── gradle/ # gradle wrapper files
├── gradlew # gradle wrapper script for Linux/Mac
├── gradlew.bat # gradle wrapper script for Windows
├── HELP.md # documentation/help about the project setup or usage
├── img/ # contains the images used in the README.md
├── README.md # You are here
├── settings.gradle # gradle settings file (defines project name and modules)
├── src
│   ├── main
│   │   ├── java
│   │   │   └── be
│   │   │       └── kdg
│   │   │           └── prog5
│   │   │               └── hcs
│   │   │                   ├── controller # Controller to manage web pages
│   │   │                   │   ├── AppointmentController.java # controls /appointments* pages
│   │   │                   │   ├── DoctorController.java # controls /doctors* pages
│   │   │                   │   ├── ErrorHandler.java # @controllerAdvice for managing exceptions
│   │   │                   │   ├── HomeController.java # controls homepage
│   │   │                   │   └── PatientController.java # control /patients* pages
│   │   │                   ├── domain
│   │   │                   │   ├── Appointment.java # Appointment entity
│   │   │                   │   ├── Doctor.java # Doctor entity
│   │   │                   │   ├── enums
│   │   │                   │   │   ├── Gender.java # enum Gender
│   │   │                   │   │   └── PrescriptionType.java # enum PrescriptionType
│   │   │                   │   ├── exception
│   │   │                   │   │   └── NotFoundException.java # Custom exception used in the project
│   │   │                   │   ├── Patient.java # Patient entity
│   │   │                   │   ├── Prescription.java # Prescription entity
│   │   │                   ├── dto
│   │   │                   │   └── PatientDto.java # Dto for patient (used in the form to Create a patient)

│   │   │                   ├── HealthcareSystemApplication.java # Class to startup the application
│   │   │                   ├── repository
│   │   │                   │   ├── AppointmentRepository.java # Jpa repository for appointments
│   │   │                   │   ├── DoctorRepository.java # Jpa repository for doctors
│   │   │                   │   └── PatientRepository.java # Jpa repository for patients
│   │   │                   ├── service
│   │   │                   │   ├── AppointmentService.java # Service layer for appointments
│   │   │                   │   ├── DoctorService.java # Service layer for doctors
│   │   │                   │   └── PatientService.java # Service layer for patients
│   │   │                   └── webapi # WIP API REST end point controllers
│   │   └── resources
│   │       ├── application.properties # Spring Boot application configuration
│   │       ├── sql
│   │       │   └── data.sql # sql to fill the database in development
│   │       ├── static
│   │       └── templates
│   │           ├── all_doctors.html # general page for all doctors
│   │           ├── all_patients.html # general page for all patients
│   │           ├── appointment.html # details page for appointment
│   │           ├── create_patient.html # page to Create a patient
│   │           ├── doctor.html # details page for doctor
│   │           ├── error.html # general error page for error
│   │           ├── fragments
│   │           │   ├── footer.html # fragment for the footer
│   │           │   ├── head.html # fragment for the head
│   │           │   ├── main.html # fragment for the main
│   │           │   └── navbar.html # fragment for the navbar
│   │           ├── index.html # homepage
│   │           ├── not-found.html # 404 error page
│   │           └── patient.html # details page for the patient
│   └── test/ # To be completed with the test for the web application
```

### License:

This project is licensed under the MIT License—see the [LICENSE](LICENSE) file for details.
