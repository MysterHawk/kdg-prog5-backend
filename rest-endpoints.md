# Rest end point created during week-4 and week-5

- **Get all doctors (OK):**

Note: This endpoint is publicly accessible but, if you are logged in as Doctor, only the details of logged in doctor will be returned,
because for the domain logic, a doctor can only see his own details, and should not be able to see other doctors' details.

```bash
GET http://localhost:8081/api/doctors
Content-Type: application/json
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
Cookie: {{spring_cookie}}
X-CSRF-TOKEN: {{csrf_token}}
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
Cookie: {{spring_cookie}}
X-CSRF-TOKEN: {{csrf_token}}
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
Cookie: {{spring_cookie}}
X-CSRF-TOKEN: {{csrf_token}}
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
Cookie: {{spring_cookie}}
X-CSRF-TOKEN: {{csrf_token}}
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
Cookie: {{spring_cookie}}
X-CSRF-TOKEN: {{csrf_token}}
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
Cookie: {{spring_cookie}}
X-CSRF-TOKEN: {{csrf_token}}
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
Cookie: {{spring_cookie}}
X-CSRF-TOKEN: {{csrf_token}}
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
Cookie: {{spring_cookie}}
X-CSRF-TOKEN: {{csrf_token}}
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
Cookie: {{spring_cookie}}
X-CSRF-TOKEN: {{csrf_token}}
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
Cookie: {{spring_cookie}}
X-CSRF-TOKEN: {{csrf_token}}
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
Cookie: {{spring_cookie}}
X-CSRF-TOKEN: {{csrf_token}}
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
Cookie: {{spring_cookie}}
X-CSRF-TOKEN: {{csrf_token}}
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

- **Delete a prescription (403 you are not allowed):**

if you are not a doctor connected to the appointment that owns the prescription, you will get a 403 error.

```bash
DELETE http://localhost:8081/api/prescriptions/2
Content-Type: application/json
Accept: application/json
Cookie: {{spring_cookie}}
X-CSRF-TOKEN: {{csrf_token}}
```

- _Response:_

```bash
HTTP/1.1 403
Content-Type: application/json
```

```bash
{
  "message": "You are not allowed to delete this prescription."
}
```

- **Delete a prescription (OK):**

```bash
DELETE http://localhost:8081/api/prescriptions/1
Content-Type: application/json
Accept: application/json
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

- **Delete a prescription (404):**

```bash
DELETE http://localhost:8081/api/prescriptions/45
Content-Type: application/json
Accept: application/json
Cookie: {{spring_cookie}}
X-CSRF-TOKEN: {{csrf_token}}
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

- **Delete a patient (404):**

```bash
DELETE http://localhost:8081/api/patients/45
Content-Type: application/json
Accept: application/json
Cookie: {{spring_cookie}}
X-CSRF-TOKEN: {{csrf_token}}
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

- **Update an appointment (403 not allowed):**

if you are another doctor not connected to the appointment you can't update it

```bash
PATCH http://localhost:8081/api/appointments/2
Content-Type: application/json
Accept: application/json
Cookie: {{spring_cookie}}
X-CSRF-TOKEN: {{csrf_token}}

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
HTTP/1.1 403
Content-Type: application/json
```

```json
{
  "message": "You are not allowed to access this appointment"
}
```
```
// you should get `You are not allowed to update this appointment.` but
// once you update an appointment you fetch it and the security checks
// already lock you up there if you are not the owner of the appointment.
```

- **Update an appointment (404 user error, doctor does not exist):**

```bash
PATCH http://localhost:8081/api/appointments/1
Content-Type: application/json
Accept: application/json
Cookie: {{spring_cookie}}
X-CSRF-TOKEN: {{csrf_token}}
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
Cookie: {{spring_cookie}}
X-CSRF-TOKEN: {{csrf_token}}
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
Cookie: {{spring_cookie}}
X-CSRF-TOKEN: {{csrf_token}}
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
Cookie: {{spring_cookie}}
X-CSRF-TOKEN: {{csrf_token}}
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
Cookie: {{spring_cookie}}
X-CSRF-TOKEN: {{csrf_token}}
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
Cookie: {{spring_cookie}}
X-CSRF-TOKEN: {{csrf_token}}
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
Cookie: {{spring_cookie}}
X-CSRF-TOKEN: {{csrf_token}}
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
Cookie: {{spring_cookie}}
X-CSRF-TOKEN: {{csrf_token}}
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
Cookie: {{spring_cookie}}
X-CSRF-TOKEN: {{csrf_token}}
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
Cookie: {{spring_cookie}}
X-CSRF-TOKEN: {{csrf_token}}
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
Cookie: {{spring_cookie}}
X-CSRF-TOKEN: {{csrf_token}}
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
Cookie: {{spring_cookie}}
X-CSRF-TOKEN: {{csrf_token}}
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
- **Update a doctor (403 you are not allowed to update this doctor):**

if you are another doctor not connected to this doctor you can't update it

```bash
PATCH http://localhost:8081/api/doctors/2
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
  "gender": "MALE",
  "birthDate": "2000-01-01"
}
```

- _Response:_

```bash
HTTP/1.1 403
Content-Type: application/json
```

```bash
{
  "message": "You can't access this resource."
}
```

- **Update a doctor (OK):**

```bash
PATCH http://localhost:8081/api/doctors/1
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
Cookie: {{spring_cookie}}
X-CSRF-TOKEN: {{csrf_token}}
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
Cookie: {{spring_cookie}}
X-CSRF-TOKEN: {{csrf_token}}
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
Cookie: {{spring_cookie}}
X-CSRF-TOKEN: {{csrf_token}}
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

- **Delete a doctor (404):**

```bash
DELETE http://localhost:8081/api/doctors/45
Content-Type: application/json
Accept: application/json
Cookie: {{spring_cookie}}
X-CSRF-TOKEN: {{csrf_token}}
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
Cookie: {{spring_cookie}}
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

The same thing happens if a doctor who doesn't own the appointment tries to access someone else's appointment — a 403 error with the same message is returned.


- **Get appointment by id (OK):**

```bash
GET http://localhost:8081/api/appointments/1
Content-Type: application/json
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
Cookie: {{spring_cookie}}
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

- **Get a patient by id (403 - patients cannot access other patients but themselves) :**

(I was logged in as David Lee)

```bash
GET http://localhost:8081/api/patients/1
Content-Type: application/json
Accept: application/json
Cookie: {{spring_cookie}}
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

- **Get a patient by id (OK):**

The result of this request will depends on:

- if you are a patient, and patiendId is the same your account you will be able to fetch the details, otherwise you get a 403
- if you are a doctor/admin you can fetch them all

```bash
GET http://localhost:8081/api/patients/1
Content-Type: application/json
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
  "name": "Mary",
  "surname": "Brown",
  "email": "mary.brown@example.com",
  "gender": "FEMALE",
  "birthDate": "1982-11-07"
}
```

- **Get a patient by id (404):**

```bash
GET http://localhost:8081/api/patients/45
Content-Type: application/json
Accept: application/json
Cookie: {{spring_cookie}}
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
Cookie: {{spring_cookie}}
X-CSRF-TOKEN: {{csrf_token}}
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

- **Update a prescription (403 you are not allowed to update this prescription):**

As a doctor not connected to the appointment that owns the prescription, you can't update this prescription

```bash
PUT http://localhost:8081/api/prescriptions/2
Content-Type: application/json
Accept: application/json
Cookie: {{spring_cookie}}
X-CSRF-TOKEN: {{csrf_token}}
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
HTTP/1.1 403
Content-Type: application/json
```

```bash
{
  "message": "You are not allowed to access this appointment"
}
```

```
// it should be `you are not allowed to update this prescription but, given the fact
// that the user is fetching the appointment to see if the doctor is connected
// the user is locked before even beginning updating the prescription because it doesnt
// have the right to access it.
```

- **Update a prescription (OK):**

```bash
PUT http://localhost:8081/api/prescriptions/1
Content-Type: application/json
Accept: application/json
Cookie: {{spring_cookie}}
X-CSRF-TOKEN: {{csrf_token}}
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
Cookie: {{spring_cookie}}
X-CSRF-TOKEN: {{csrf_token}}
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
Cookie: {{spring_cookie}}
X-CSRF-TOKEN: {{csrf_token}}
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
Cookie: {{spring_cookie}}
X-CSRF-TOKEN: {{csrf_token}}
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