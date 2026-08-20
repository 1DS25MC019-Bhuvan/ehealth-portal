USE ehealth_db;

-- 1 Admin
INSERT INTO users (name, email, password, phone, role) VALUES
('System Admin', 'admin@ehealth.com', 'admin123', '9000000000', 'ADMIN');

-- 3 Patients (users + patients)
INSERT INTO users (name, email, password, phone, role) VALUES
('Rahul Sharma', 'rahul@ehealth.com', 'pass123', '9111111111', 'PATIENT'),
('Priya Nair', 'priya@ehealth.com', 'pass123', '9222222222', 'PATIENT'),
('Aman Verma', 'aman@ehealth.com', 'pass123', '9333333333', 'PATIENT');

INSERT INTO patients (user_id, age, gender, address) VALUES
(2, 28, 'Male', 'Bengaluru, Karnataka'),
(3, 34, 'Female', 'Mumbai, Maharashtra'),
(4, 41, 'Male', 'Delhi');

-- 5 Doctors (users + doctors)
INSERT INTO users (name, email, password, phone, role) VALUES
('Dr. Anjali Mehta', 'anjali@ehealth.com', 'doc123', '9444444444', 'DOCTOR'),
('Dr. Suresh Rao', 'suresh@ehealth.com', 'doc123', '9555555555', 'DOCTOR'),
('Dr. Kavita Iyer', 'kavita@ehealth.com', 'doc123', '9666666666', 'DOCTOR'),
('Dr. Vikram Singh', 'vikram@ehealth.com', 'doc123', '9777777777', 'DOCTOR'),
('Dr. Neha Kapoor', 'neha@ehealth.com', 'doc123', '9888888888', 'DOCTOR');

INSERT INTO doctors (user_id, specialization, qualification, experience) VALUES
(5, 'Cardiology', 'MD Cardiology', 12),
(6, 'Dermatology', 'MD Dermatology', 8),
(7, 'Pediatrics', 'MD Pediatrics', 15),
(8, 'Orthopedics', 'MS Orthopedics', 10),
(9, 'General Medicine', 'MBBS, MD', 6);

-- Appointments
INSERT INTO appointments (patient_id, doctor_id, appointment_date, appointment_time, reason, status) VALUES
(1, 1, '2026-08-25', '10:00 AM', 'Chest pain and fatigue', 'PENDING'),
(1, 3, '2026-08-26', '11:30 AM', 'Child fever checkup', 'ACCEPTED'),
(2, 2, '2026-08-24', '02:00 PM', 'Skin rash', 'COMPLETED'),
(2, 4, '2026-08-27', '09:00 AM', 'Knee pain', 'PENDING'),
(3, 5, '2026-08-23', '04:00 PM', 'General checkup', 'COMPLETED'),
(3, 1, '2026-08-28', '10:30 AM', 'Follow-up consultation', 'REJECTED');

-- Prescriptions (only for COMPLETED appointments)
INSERT INTO prescriptions (appointment_id, patient_id, doctor_id, medicine, dosage, duration, instructions) VALUES
(3, 2, 2, 'Cetirizine', '10mg once daily', '5 days', 'Take after food, avoid dust exposure'),
(5, 3, 5, 'Paracetamol', '650mg twice daily', '3 days', 'Take after meals, stay hydrated');
