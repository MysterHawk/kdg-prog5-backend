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
| View details of a patient              |   ✅   |   ✅    |         |           |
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

\* Only for appointments/prescriptions created/connected to the doctor/patient.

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
