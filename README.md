# Programming 5 project
## Made by: Antonio Gagliarducci
## Student n. 0159554-86
## Class ACS201
## Academic year 2024-2025

### Description:

This is a simple Spring Boot project that uses Spring Data JPA to interact with a PostgreSQL database.

Essentially it is Healthcare management system, where you can manage patients, doctors, appointments and prescriptions.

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

## Week 2:

- **Searching Appointment (OK):**

Searches for appointments by patient name, surname, email, doctor name/surname/email, date of appointment (dd-MM-yyyy, yyyy, HH24:MI), or location.

(in this case the name of the patient is david)

```http request
GET http://localhost:8081/api/appointments?searchTerm=david
Accept: application/json
```

- _Response:_

```http request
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

```http request
GET http://localhost:8081/api/appointments?searchTerm=asd
Accept: application/json
```

- _Response:_

```http request
HTTP/1.1 204
```

```json
<Response body is empty>
```


- **Get a doctor by id (OK):**

```http request
GET http://localhost:8081/api/doctors/1
Accept: application/json
```

- _Response:_

```http request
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

```http request
GET http://localhost:8081/api/doctors/45
Accept: application/json
```

- _Response:_

```http request
HTTP/1.1 404
```

```json
{
  "message": "Doctor with ID 45 was not found"
}
```

- **Delete an appointment (OK):**

```http request
DELETE http://localhost:8081/api/appointments/1
```

- _Response:_

```http request
HTTP/1.1 204
```
```json
<Response body is empty>
```

- **Delete an appointment (404 not found):**

```http request
DELETE http://localhost:8081/api/appointments/45
```

- _Response:_

```http request
HTTP/1.1 404
```

```json
{
  "message": "Appointment with ID 45 was not found"
}
```

## Week 3

- **Create a new doctor (OK)**

```http request

POST http://localhost:8081/api/doctors
Content-Type: application/json
Accept: application/json

{
    "name": "John",
    "surname": "Doe",
    "email": "john.doe@mail.com",
    "gender": "MALE",
    "birthDate": "1990-01-01"
}
```

- _Response:_

```http request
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

- **Create a new doctor (400 error):**

```http request
POST http://localhost:8081/api/doctors
Content-Type: application/json
Accept: application/json

{
  "name": "",
  "surname": "",
  "email": "@",
  "birthDate": "20",
  "gender": "asd"
}
```

- _Response:_

```http request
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

- **Update information of a patient (OK):**

```http request
PATCH http://localhost:8081/api/patients/1
Content-Type: application/json
Accept: application/json

{
  "name": "Matilda",
  "gender": "OTHER"
}
```

- _Response:_

```http request
HTTP/1.1 204
```

```
<Response body is empty>
```

- **Update information of a patient (400 error):**

```http request
PATCH http://localhost:8081/api/patients/1
Content-Type: application/json
Accept: application/json

{
  "name": "",
  "surname": "",
  "email": "asd",
  "gender": "asd",
  "birthDate": "2026"
}
```

- _Response:_

```http request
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
│   │   │                   │   └── PatientDto.java # Dto for patient (used in the form to create a new patient)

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
│   │           ├── create_patient.html # page to create a new patient
│   │           ├── doctor.html # details page for doctor
│   │           ├── error.html # general error page for error
│   │           ├── fragments
│   │           │   ├── footer.html # fragment for the footer
│   │           │   ├── head.html # fragment for the head
│   │           │   ├── main.html # fragment for the main
│   │           │   └── navbar.html # fragment for the navbar
│   │           ├── index.html # homepage
│   │           ├── not-found.html # 404 error page
│   │           └── patient.html # detailes page for the patient
│   └── test/ # To be completed with the test for the web application
```

### License:

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.
