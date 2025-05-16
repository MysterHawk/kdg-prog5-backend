INSERT INTO doctors (name, surname, email, gender, birth_date)
VALUES ('Emily', 'Johnson', 'emily.johnson@example.com', 'FEMALE', '1978-09-23'),
       ('Sarah', 'Smith', 'sarah.smith@example.com', 'FEMALE', '1975-06-18'),
       ('Alex', 'Green', 'alex.green@example.com', 'MALE', '1985-07-14');

INSERT INTO patients (name, surname, email, gender, birth_date)
VALUES ('Mary', 'Brown', 'mary.brown@example.com', 'FEMALE', '1982-11-07'),
       ('David', 'Lee', 'david.lee@example.com', 'MALE', '1993-04-25'),
       ('Michael', 'Wilson', 'michael.wilson@example.com', 'MALE', '1988-02-13');

-- use previously inserted values, use different doctors and patients each time (from previous values)
INSERT INTO appointments (doctor_id, patient_id, date_appointment, location)
VALUES ((SELECT id FROM doctors WHERE name = 'Emily' AND surname = 'Johnson'),
       (SELECT id FROM patients WHERE name = 'Mary' AND surname = 'Brown'),
       '2023-10-15 10:00:00', 'Room 101'),
      ((SELECT id FROM doctors WHERE name = 'Sarah' AND surname = 'Smith'),
       (SELECT id FROM patients WHERE name = 'David' AND surname = 'Lee'),
       '2023-10-20 14:30:00', 'Room 202'),
      ((SELECT id FROM doctors WHERE name = 'Alex' AND surname = 'Green'),
       (SELECT id FROM patients WHERE name = 'Michael' AND surname = 'Wilson'),
       '2025-10-25 09:15:00', 'Room 303');

-- Insert a prescription for an appointment using previously inserted values
-- example of a prescription type
-- (PrescriptionType (MEDICATION, THERAPY, DIET, LAB_TEST, REFILL, MEDICAL_LEAVE))
INSERT INTO prescription (appointment_id, quantity, description, name, prescription_type)
VALUES ((SELECT id FROM appointments WHERE doctor_id = (SELECT id FROM doctors WHERE name = 'Emily' AND surname = 'Johnson')
       AND patient_id = (SELECT id FROM patients WHERE name = 'Mary' AND surname = 'Brown')
       AND date_appointment = '2023-10-15 10:00:00'),
       3,
       'Take one tablet three times a day',
       'Paracetamol',
       'MEDICATION'),
      ((SELECT id FROM appointments WHERE doctor_id = (SELECT id FROM doctors WHERE name = 'Sarah' AND surname = 'Smith')
       AND patient_id = (SELECT id FROM patients WHERE name = 'David' AND surname = 'Lee')
       AND date_appointment = '2023-10-20 14:30:00'),
       5,
       'Follow the diet plan provided, daily, vegetables and fruits 3 times a day',
       'Diet Plan',
       'DIET'),
       ((SELECT id FROM appointments WHERE doctor_id = (SELECT id FROM doctors WHERE name = 'Alex' AND surname = 'Green')
                                       AND patient_id = (SELECT id FROM patients WHERE name = 'Michael' AND surname = 'Wilson')
                                       AND date_appointment = '2025-10-25 09:15:00'),
        2,
        'Take two tablets twice a day',
        'Ibuprofen',
        'MEDICATION');

INSERT into application_user(doctor_id, patient_id, role, username, password)

VALUES ((SELECT id FROM doctors WHERE name = 'Emily' AND surname = 'Johnson'), NULL, 'DOCTOR', 'emily_johnson', '$2y$10$DPJYefdgG.Bl7aijpPo5l.8OU5zh0eHA6y3Yaos1c92jGaVksFFYq'),
       (NULL, (SELECT id FROM patients WHERE name = 'David' AND surname = 'Lee'), 'PATIENT', 'david_lee', '$2y$10$4tr2zoeMAoeA.sHz6DqZ7O.3Gl8tNSZRasZgiNUR.NnEm0wbgooBm'),
       (NULL, NULL, 'ADMIN', 'sarah_connor', '$2y$10$EoaZdJuXzQ6aDXcFENLJh.MM4pvQraU.071TNoFVtSXmXFiz7fEue');