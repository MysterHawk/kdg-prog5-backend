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
- If you're logged in as a doctor/patient, you will only receive your own appointments.
- If you're logged in as an administrator, you will see all appointments.

```bash
GET http://localhost:8081/api/appointments?searchTerm=david
Accept: application/json
Cookie: {{spring_cookie}}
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
Cookie: {{spring_cookie}}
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
Cookie: {{spring_cookie}}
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
Cookie: {{spring_cookie}}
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

- **Delete an appointment (403 not allowed):**

if you are a doctor, and you try to delete an appointment that you don't own, you will get a 403 error.

```bash
DELETE http://localhost:8081/api/appointments/2
Cookie: {{spring_cookie}}
X-CSRF-TOKEN: {{csrf_token}}
```

- _Response:_

```bash
HTTP/1.1 403 
Content-Type: application/json
```

```json
{
  "message": "You are not allowed to access this appointment"
}
```

- **Delete an appointment (OK):**

```bash
DELETE http://localhost:8081/api/appointments/1
Cookie: {{spring_cookie}}
X-CSRF-TOKEN: {{csrf_token}}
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
Cookie: {{spring_cookie}}
X-CSRF-TOKEN: {{csrf_token}}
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
Cookie: {{spring_cookie}}
X-CSRF-TOKEN: {{csrf_token}}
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
Cookie: {{spring_cookie}}
X-CSRF-TOKEN: {{csrf_token}}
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
Cookie: {{spring_cookie}}
X-CSRF-TOKEN: {{csrf_token}}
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

- **Update a patient (403 you are not allowed to update this patient):**

if you are a patient and not the owner of the patient you are trying to update you will get a 403 error.

```bash
PATCH http://localhost:8081/api/patients/1
Content-Type: application/json
Accept: application/json
Cookie: {{spring_cookie}}
X-CSRF-TOKEN: {{csrf_token}}
```

```json
{
  "name": "Matilda",
  "gender": "OTHER"
}
```

- _Response:_

```bash
HTTP/1.1 403
Content-Type: application/json
```

```json
{
  "message": "You are not allowed to access this resource."
}
```

- **Update a patient (OK):**

```bash
PATCH http://localhost:8081/api/patients/1
Content-Type: application/json
Accept: application/json
Cookie: {{spring_cookie}}
X-CSRF-TOKEN: {{csrf_token}}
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
Cookie: {{spring_cookie}}
X-CSRF-TOKEN: {{csrf_token}}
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
Cookie: {{spring_cookie}}
X-CSRF-TOKEN: {{csrf_token}}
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
Cookie: {{spring_cookie}}
X-CSRF-TOKEN: {{csrf_token}}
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

To keep the readme short, I will link to an external file with the descriptions of rest endpoints:

- [Rest endpoints](rest-endpoints.md)

## Week 5

### List of users:

- **[ROLE_ADMIN]** → **username**: sarah_connor **password**: admin 
- **[ROLE_DOCTOR]** → **username**: emily_johnson **password**: doctor
- **[ROLE_PATIENT]** → **username**: david_lee **password**: patient

### Description of roles:

### 🔐 Role Legend
- [Admin] = Admin can do this
- [Doctor] = Doctor can do this
- [Patient] = Patient can do this
- [Anonymous] = Anonymous user can do this

### Actions and Role Access

| Action                                 | Admin | Doctor | Patient | Anonymous |
|----------------------------------------|:-----:|:------:|:-------:|:---------:|
| View homepage                          |   ✅   |   ✅    |    ✅    |     ✅     |
| Register                               |       |        |         |     ✅     |
| Login                                  |       |        |         |     ✅     |
| View all doctors                       |   ✅   |        |    ✅    |           |
| View all patients                      |   ✅   |   ✅    |         |           |
| View all appointments                  |   ✅   |   ✅*   |   ✅*    |           |
| View details of a doctor               |   ✅   |        |    ✅    |           |
| View details of a patient              |   ✅   |   ✅    |   ✅*    |           |
| View details of an appointment         |   ✅   |   ✅*   |   ✅*    |           |
| Edit own profile                       |       |   ✅    |    ✅    |           |
| Update patient profile                 |   ✅   |   ✅    |         |           |
| Update doctor profile                  |   ✅   |        |         |           |
| Update appointment                     |   ✅   |   ✅*   |         |           |
| Update prescription                    |   ✅   |   ✅*   |         |           |
| Create doctors                         |   ✅   |        |         |           |
| Create patients                        |   ✅   |   ✅    |         |           |
| Create appointments                    |   ✅   |   ✅    |    ✅    |           |
| Create appointments with prescriptions |   ✅   |   ✅    |         |           |
| Delete doctors                         |   ✅   |        |         |           |
| Delete patients                        |   ✅   |        |         |           |
| Delete appointments                    |   ✅   |   ✅*   |         |           |
| Delete prescriptions                   |   ✅   |   ✅*   |         |           |

\* Only for appointments/prescriptions/user created/connected to the doctor/patient.

### Information hidden for anonymous users:

These pages are hidden from anonymous users:

| Page                                                                     | Admin | Doctor | Patient | Anonymous |
|--------------------------------------------------------------------------|:-----:|:------:|:-------:|:---------:|
| [New doctor page](http://localhost:8081/doctors/new)                     |   ✅   |        |         |           |
| [Doctor page](http://localhost:8081/doctors/1)                           |   ✅   |        |    ✅    |           |
| [Patients page](http://localhost:8081/patients)                          |   ✅   |   ✅    |         |           |
| [Patient page](http://localhost:8081/patients/1)                         |   ✅   |   ✅    |         |           |
| [New patient page](http://localhost:8081/patients/new)                   |   ✅   |   ✅    |         |           |
| [Appointments page](http://localhost:8081/appointments)                  |   ✅   |   ✅*   |   ✅*    |           |
| [Appointment page](http://localhost:8081/appointments/1)                 |   ✅   |   ✅    |    ✅    |           |
| [New appointment page](http://localhost:8081/appointments/new)           |   ✅   |   ✅    |    ✅    |           |
| [Update profile page for doctor](http://localhost:8081/doctors/update)   |       |   ✅    |         |           |
| [Update profile page for patient](http://localhost:8081/patients/update) |       |        |    ✅    |           |
| [Edit page for patient](http://localhost:8081/patients/edit/1)           |   ✅   |   ✅    |         |           |
| [Edit page for doctor](http://localhost:8081/doctors/edit/1)             |   ✅   |        |         |           |
| [Edit page for appointment](http://localhost:8081/appointments/edit/1)   |   ✅   |   ✅*   |         |           |

\* Only for appointments created/connected to the logged-in doctor or patient.

In the pages that manages appointments/doctors/patients I have hidden the edit/delete buttons if the user does not have the right permissions.

in the doctors page ive hidden the button to create a new doctor if the user is not an admin.

in the patients page ive hidden the button to create a new patient if the user is not a doctor/admin (this check is not needed because the patient can only be created by a doctor, but I've done it anyway for consistency)

In the navbar for:
- anonymous users: only the doctors, login and register buttons are visible
- doctors: only the appointments, patients, logout and update profile buttons are visible
- patients: only the doctors, appointments, logout and update profile buttons are visible
- admins: all the buttons are visible (apart for update profile)

#### Other pages accessible by anonymous users:

| Page                                            | Admin | Doctor | Patient | Anonymous |
|-------------------------------------------------|:-----:|:------:|:-------:|:---------:|
| [Home page](http://localhost:8081/)             |   ✅   |   ✅    |    ✅    |     ✅     |
| [Doctors page](http://localhost:8081/doctors)   |   ✅   |        |    ✅    |     ✅     |
| [Register page](http://localhost:8081/register) |       |        |         |     ✅     |
| [Login page](http://localhost:8081/login)       |       |        |         |     ✅     |

### How user are releated to other entities:

![](./img/schema_with_app_user.png)

- `PATIENT` can only read their own data (`appointments`, `patients`), update their profile `patient`
- `DOCTOR` can read/update/delete only his own `appointments` and `prescriptions` connected to his `appointments`, and can read/update the `patients` and its own profile `doctor`
- `ADMIN` can do read/update/delete on `appointments`, `prescriptions`, `patients` and `doctors`

For appointments:
- `PATIENT` can create `appointments` but limited without `prescriptions`.
- `ADMIN`/`DOCTOR` can create `appointments` with `prescriptions`

When you sign up in the platform, you will be automatically assigned to the `PATIENT` role.

## Week 6:

### New Spring Profile

- `test`: Postgres database from the docker compose file that is used for testing.

## Week 8:

Instructions for testing the application didn't change. Refer to the readme "How to test" section.

### Code coverage

![summary of the code coverage](img/cc.png)

### Test added:

- MVC integration tests:
  - `controller/PatientControllerTest`
- API integration/role verification tests:
  - `webapi/AppointmentApiControllerTest`
  - `webapi/DoctorApiControllerTest`
  - `webapi/PatientApiControllerTest`
  - `webapi/PrescriptionApiControllerTest`

## Week 10:

Instructions for testing the application didn't change. Refer to the readme "How to test" section.

### Test added:

- Mocking/'verify' tests:
  - `webapi/DoctorApiControllerUnitTest`
  - `service/DoctorServiceUnitTest`
  - `service/PatientServiceUnitTest`

### Test report for CI Pipeline:
[Test Report](https://gitlab.com/kdg-ti/programming-5/projects-24-25/acs201/antonio.gagliarducci/spring-backend/-/pipelines/1968409705/test_report?job_name=test)


## Week 11:

Link to the Gitlab repository with the frontend project: [Frontend Repository](https://gitlab.com/kdg-ti/programming-5/projects-24-25/acs201/antonio.gagliarducci/Client)

## Week 12:

### Bootstrap icons used:

To see all these pages you need to be logged in as a doctor or admin.

Access the platform as `sarah_connor` (password: admin) or `emily_johnson` (password: doctor).

<svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" class="bi bi-person-add" viewBox="0 0 16 16">
  <path d="M12.5 16a3.5 3.5 0 1 0 0-7 3.5 3.5 0 0 0 0 7m.5-5v1h1a.5.5 0 0 1 0 1h-1v1a.5.5 0 0 1-1 0v-1h-1a.5.5 0 0 1 0-1h1v-1a.5.5 0 0 1 1 0m-2-6a3 3 0 1 1-6 0 3 3 0 0 1 6 0M8 7a2 2 0 1 0 0-4 2 2 0 0 0 0 4"/>
  <path d="M8.256 14a4.5 4.5 0 0 1-.229-1.004H3c.001-.246.154-.986.832-1.664C4.484 10.68 5.711 10 8 10q.39 0 .74.025c.226-.341.496-.65.804-.918Q8.844 9.002 8 9c-5 0-6 3-6 4s1 1 1 1z"/>
</svg>

<svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" class="bi bi-calendar-check" viewBox="0 0 16 16">
  <path d="M10.854 7.146a.5.5 0 0 1 0 .708l-3 3a.5.5 0 0 1-.708 0l-1.5-1.5a.5.5 0 1 1 .708-.708L7.5 9.793l2.646-2.647a.5.5 0 0 1 .708 0"/>
  <path d="M3.5 0a.5.5 0 0 1 .5.5V1h8V.5a.5.5 0 0 1 1 0V1h1a2 2 0 0 1 2 2v11a2 2 0 0 1-2 2H2a2 2 0 0 1-2-2V3a2 2 0 0 1 2-2h1V.5a.5.5 0 0 1 .5-.5M1 4v10a1 1 0 0 0 1 1h12a1 1 0 0 0 1-1V4z"/>
</svg>

<svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" class="bi bi-search" viewBox="0 0 16 16">
  <path d="M11.742 10.344a6.5 6.5 0 1 0-1.397 1.398h-.001q.044.06.098.115l3.85 3.85a1 1 0 0 0 1.415-1.414l-3.85-3.85a1 1 0 0 0-.115-.1zM12 6.5a5.5 5.5 0 1 1-11 0 5.5 5.5 0 0 1 11 0"/>
</svg>

#### Url

- add user icon <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" class="bi bi-person-add" viewBox="0 0 16 16">
  <path d="M12.5 16a3.5 3.5 0 1 0 0-7 3.5 3.5 0 0 0 0 7m.5-5v1h1a.5.5 0 0 1 0 1h-1v1a.5.5 0 0 1-1 0v-1h-1a.5.5 0 0 1 0-1h1v-1a.5.5 0 0 1 1 0m-2-6a3 3 0 1 1-6 0 3 3 0 0 1 6 0M8 7a2 2 0 1 0 0-4 2 2 0 0 0 0 4"/>
  <path d="M8.256 14a4.5 4.5 0 0 1-.229-1.004H3c.001-.246.154-.986.832-1.664C4.484 10.68 5.711 10 8 10q.39 0 .74.025c.226-.341.496-.65.804-.918Q8.844 9.002 8 9c-5 0-6 3-6 4s1 1 1 1z"/>
  </svg>
  - [http://localhost:8081/doctors](http://localhost:8081/doctors)
  - [http://localhost:8081/patients](http://localhost:8081/patients)

- search/add new appointment icons <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" class="bi bi-calendar-check" viewBox="0 0 16 16">
  <path d="M10.854 7.146a.5.5 0 0 1 0 .708l-3 3a.5.5 0 0 1-.708 0l-1.5-1.5a.5.5 0 1 1 .708-.708L7.5 9.793l2.646-2.647a.5.5 0 0 1 .708 0"/>
  <path d="M3.5 0a.5.5 0 0 1 .5.5V1h8V.5a.5.5 0 0 1 1 0V1h1a2 2 0 0 1 2 2v11a2 2 0 0 1-2 2H2a2 2 0 0 1-2-2V3a2 2 0 0 1 2-2h1V.5a.5.5 0 0 1 .5-.5M1 4v10a1 1 0 0 0 1 1h12a1 1 0 0 0 1-1V4z"/>
  </svg>
  <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" class="bi bi-search" viewBox="0 0 16 16">
  <path d="M11.742 10.344a6.5 6.5 0 1 0-1.397 1.398h-.001q.044.06.098.115l3.85 3.85a1 1 0 0 0 1.415-1.414l-3.85-3.85a1 1 0 0 0-.115-.1zM12 6.5a5.5 5.5 0 1 1-11 0 5.5 5.5 0 0 1 11 0"/>
  </svg>
  - [http://localhost:8081/appointments](http://localhost:8081/appointments)

#### Source file path

- add user icon <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" class="bi bi-person-add" viewBox="0 0 16 16">
  <path d="M12.5 16a3.5 3.5 0 1 0 0-7 3.5 3.5 0 0 0 0 7m.5-5v1h1a.5.5 0 0 1 0 1h-1v1a.5.5 0 0 1-1 0v-1h-1a.5.5 0 0 1 0-1h1v-1a.5.5 0 0 1 1 0m-2-6a3 3 0 1 1-6 0 3 3 0 0 1 6 0M8 7a2 2 0 1 0 0-4 2 2 0 0 0 0 4"/>
  <path d="M8.256 14a4.5 4.5 0 0 1-.229-1.004H3c.001-.246.154-.986.832-1.664C4.484 10.68 5.711 10 8 10q.39 0 .74.025c.226-.341.496-.65.804-.918Q8.844 9.002 8 9c-5 0-6 3-6 4s1 1 1 1z"/>
  </svg> `bi bi-person-add`
  - `src/main/resources/templates/all_patients.html`
  - `src/main/resources/templates/all_doctors.html`
- search/add new appointment icons <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" class="bi bi-calendar-check" viewBox="0 0 16 16">
  <path d="M10.854 7.146a.5.5 0 0 1 0 .708l-3 3a.5.5 0 0 1-.708 0l-1.5-1.5a.5.5 0 1 1 .708-.708L7.5 9.793l2.646-2.647a.5.5 0 0 1 .708 0"/>
  <path d="M3.5 0a.5.5 0 0 1 .5.5V1h8V.5a.5.5 0 0 1 1 0V1h1a2 2 0 0 1 2 2v11a2 2 0 0 1-2 2H2a2 2 0 0 1-2-2V3a2 2 0 0 1 2-2h1V.5a.5.5 0 0 1 .5-.5M1 4v10a1 1 0 0 0 1 1h12a1 1 0 0 0 1-1V4z"/>
  </svg>
  <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" class="bi bi-search" viewBox="0 0 16 16">
  <path d="M11.742 10.344a6.5 6.5 0 1 0-1.397 1.398h-.001q.044.06.098.115l3.85 3.85a1 1 0 0 0 1.415-1.414l-3.85-3.85a1 1 0 0 0-.115-.1zM12 6.5a5.5 5.5 0 1 1-11 0 5.5 5.5 0 0 1 11 0"/>
  </svg> `bi bi-calendar-check`, `bi bi-search`
  - `src/main/resources/templates/all_appointments.html`

### Custom client-side validation:

For the client-side validation I've used the `joi` library.

To see the page log in as `sarah_connor` (password: admin);

#### Url

- [http://localhost:8081/doctors/new](http://localhost:8081/doctors/new)

#### Source file:
For the js:

- `src/main/js/create_doctor.js`

For the html template:
- `src/main/resources/templates/create_doctor.html`

### NPM dependencies added to the project:

- **Axios**: For making HTTP requests to the backend.
- **Axios-retry**: For retrying failed HTTP requests.
- **Sweetalert2**: For displaying alerts and confirmation dialogs.

All the npm dependencies are used platform-wide, so they are kind of used everywhere where there is a call to the backend or an alert/confirmation dialog.

#### Axios/Axios-retry

I've rewritten my `safeFetch` function that I used to wrap `fetch` with `axios` and `axios-retry` to handle retries on failed requests.

##### Source files:

You can find the `safeFetch` function in the `src/main/js/tools.js` file.

`SafeFetch` is used in the following files:
- `src/main/js/appointments.js`
- `src/main/js/create_doctor.js`
- `src/main/js/doctor.js`
- `src/main/js/doctors.js`
- `src/main/js/patients.js`
- `src/main/js/patient.js`
- `src/main/js/forms.js`

##### Urls:

To test it enter as admin with `sarah_connor` (password: admin) so that you can access all the pages.

- [http://localhost:8081/appointments](http://localhost:8081/appointments) (to fetch all appointments/delete appointment)
- [http://localhost:8081/doctors/new](http://localhost:8081/doctors/new) (to create a new doctor)
- [http://localhost:8081/doctors/1](http://localhost:8081/doctors/1) (to fetch a doctor by id)
- [http://localhost:8081/doctors](http://localhost:8081/doctors) (to fetch all doctors/delete doctor)
- [http://localhost:8081/patients](http://localhost:8081/patients) (to fetch all patients/delete patient)
- [http://localhost:8081/patients/1](http://localhost:8081/patients/1) (to fetch a patient by id/update patient)
- [http://localhost:8081/doctors/edit/1](http://localhost:8081/doctors/edit/1) (to edit a doctor)
- [http://localhost:8081/patients/edit/2](http://localhost:8081/patients/edit/2) (to edit a patient)
- [http://localhost:8081/appointments/new](http://localhost:8081/appointments/new) (to create a new appointment/prescriptions)
- [http://localhost:8081/appointments/edit/1](http://localhost:8081/appointments/edit/1) (to edit an appointment/prescriptions)
- [http://localhost:8081/doctors/update](http://localhost:8081/doctors/update) (to update a doctor profile)
- [http://localhost:8081/doctors/update](http://localhost:8081/patients/update) (to update a patient profile)

#### Sweetalert2

For sweetalert2, I created two wrappers to handle alert and confirm (`alertAsync` and `confirmAsync`).

`alertAsync` is used to display alerts, while `confirmAsync` is used to display confirmation dialogs

`alertAsync` has a function to decide automatically the type of alert based on the message passed to it (success, error, info, warning).

##### Source files:

You can find `alertAsync` and `confirmAsync` in the `src/main/js/ui.js` file.

`AlertAsync` is used in the following files:
- `src/main/js/create_doctor.js`
- `src/main/js/doctors.js`
- `src/main/js/forms.js`
- `src/main/js/patients.js`

`ConfirmAsync` is used in the following files:
- `src/main/js/appointments.js`
- `src/main/js/doctors.js`
- `src/main/js/patients.js`


##### Urls:

To test it enter as admin with `sarah_connor` (password: admin) so that you can access all the pages.

- for `alertAsync`:
  - http://localhost:8081/doctors/new (after creating a new doctor)
  - http://localhost:8081/doctors (on delete after confirmation)
  - http://localhost:8081/patients (on delete after confirmation)
  - http://localhost:8081/appointments (on delete after confirmation)
  - http://localhost:8081/appointments/new (after creating a new appointment)
  - http://localhost:8081/appointments/edit/1 (on edit after update/error)
  - http://localhost:8081/patients/edit/1 (on edit after update/error)
  - http://localhost:8081/doctors/edit/1 (on edit after update/error)
  - [http://localhost:8081/doctors/update](http://localhost:8081/doctors/update) (on update after success/error)
  - [http://localhost:8081/doctors/update](http://localhost:8081/patients/update) (on update after success/error)

- for `confirmAsync`:
  - http://locahost:8081/appointments (on delete for confirmation)
  - http://localhost:8081/doctors (on delete for confirmation)
  - http://localhost:8081/patients (on delete for confirmation)


## PMD Static Code Analysis

This project uses [PMD](https://pmd.github.io) for static code analysis to enforce coding standards and detect potential bugs.

There are two Gradle tasks available for PMD:

- `pmdMain`: Analyzes the main source code.
- `pmdTest`: Analyzes the test source code.

### Running PMD

You can run PMD tasks via Gradle:

- On Linux/macOS/*BSD:
```bash
./gradlew pmdMain    # Run PMD analysis on main source code
./gradlew pmdTest    # Run PMD analysis on test code
```

- On Windows (Command Prompt or PowerShell):

```powershell
.\gradlew.bat pmdMain    # Run PMD analysis on main source code
.\gradlew.bat pmdTest    # Run PMD analysis on test code
```


## Requirements:

- Java 21
- Docker
- Docker compose
- Node.js LTS 22 or higher (to build the frontend)

## How to test:

Run:

```bash
./gradlew test
```

## Build instructions:

1. Clone this repository

```angular2html
git clone https://gitlab.com/kdg-ti/programming-5/projects-24-25/acs201/antonio.gagliarducci/spring-backend.git prog5-project
cd prog5-project
```
2. Build gradle dependencies:

**Windows:**

#### Week 12 - Combined build frontend and backend (webpack + gradle)

Now you need to also install the npm dependencies and build the frontend using Gradle.

```powershell
.\gradlew.bat build # Build the project
.\gradlew npmInstall # Install npm dependencies
```

**Linux/MacOS/*BSD:**
```bash
./gradlew build # Build the project
./gradlew npmInstall # Install npm dependencies
```

3. Run the docker compose file to start the database:

**Windows\Linux/MacOS/*BSD:**

```bash
docker-compose up -d
```

4. Run the project


#### Week 12 - Combined build frontend and backend (webpack + gradle)

Now when you run bootRun, it will also build the frontend using webpack and serve it with the Spring Boot application.

**Windows:**

```powershell
.\gradlew.bat bootRun # Run the Spring Boot application and build the frontend
```

**Linux/MacOS/*BSD:**
```bash
./gradlew bootRun # Run the Spring Boot application and build the frontend
```

### License:

This project is under the GNU AGPLv3 license. See LICENSE file for details