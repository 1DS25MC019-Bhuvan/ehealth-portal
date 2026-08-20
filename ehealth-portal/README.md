# E-Health Service Portal

A simple MCA academic project demonstrating Java OOP, Collections, Streams,
JDBC (via Spring JdbcTemplate), Spring Boot REST APIs, MySQL, and a
Bootstrap frontend.

**No JPA/Hibernate, no Spring Security/JWT, no microservices.**

---

## 1. Prerequisites

- Java 17 (JDK)
- Maven 3.6+
- MySQL Server (running locally, e.g. via MySQL Workbench / XAMPP)

## 2. Create the database

Open MySQL Workbench (or the `mysql` CLI) and run the two scripts in order:

```
src/main/resources/schema.sql   -- creates the ehealth_db database and 5 tables
src/main/resources/data.sql     -- inserts sample admin/patients/doctors/appointments
```

Example via CLI:
```
mysql -u root -p < src/main/resources/schema.sql
mysql -u root -p < src/main/resources/data.sql
```

## 3. Configure your MySQL password

Open `src/main/resources/application.properties` and change:
```
spring.datasource.password=YOUR_PASSWORD
```
to your actual MySQL root password.

## 4. Run the project

From the project root:
```
mvn spring-boot:run
```

Or build a jar and run it:
```
mvn clean package
java -jar target/ehealth-portal.jar
```

The app starts on **http://localhost:8080**

## 5. Try it out

Open **http://localhost:8080** in your browser. Use the sample logins below
(from `data.sql`), or register a new patient account:

| Role    | Email                | Password |
|---------|-----------------------|----------|
| Admin   | admin@ehealth.com     | admin123 |
| Doctor  | anjali@ehealth.com    | doc123   |
| Patient | rahul@ehealth.com     | pass123  |

## 6. Testing the REST APIs with Postman

Base URL: `http://localhost:8080/api`

```
POST /auth/register           { name, email, password, phone, age, gender, address }
POST /auth/login              { email, password, role }

GET  /doctors
GET  /doctors/{id}
GET  /doctors/search?specialization=Cardiology
GET  /doctors/sorted-by-experience
POST /doctors                 { name, email, phone, specialization, qualification, experience }
PUT  /doctors/{id}            { specialization, qualification, experience }
DELETE /doctors/{id}

POST /appointments            { patientId, doctorId, appointmentDate: "2026-08-25", appointmentTime, reason }
GET  /appointments/patient/{patientId}
GET  /appointments/doctor/{doctorId}
GET  /appointments
PUT  /appointments/{id}/accept
PUT  /appointments/{id}/reject
PUT  /appointments/{id}/complete

POST /prescriptions           { appointmentId, medicine, dosage, duration, instructions }
GET  /prescriptions/patient/{patientId}

GET  /admin/patients
```

## 7. Common errors and solutions

| Problem | Likely Cause | Fix |
|---|---|---|
| `Communications link failure` on startup | MySQL isn't running, or wrong port | Start MySQL; confirm it's on port 3306 |
| `Access denied for user 'root'` | Wrong password in `application.properties` | Update `spring.datasource.password` |
| `Unknown database 'ehealth_db'` | You haven't run `schema.sql` yet | Run `schema.sql` in MySQL first |
| Login always says "Invalid email, password, or role" | Wrong role selected, or `data.sql` wasn't run | Double check role dropdown matches account type; re-run `data.sql` |
| `Table 'ehealth_db.users' doesn't exist` | `schema.sql` wasn't run, or run against the wrong DB | Re-run `schema.sql`, make sure `USE ehealth_db;` executed |
| Port 8080 already in use | Another app is using that port | Change `server.port` in `application.properties`, or stop the other app |
| Frontend loads but API calls fail with 404 | App not running, or wrong URL | Confirm `mvn spring-boot:run` is active and you're on `localhost:8080` |

## 8. Project layers (architecture)

```
Frontend (HTML/CSS/Bootstrap/JS via fetch())
        ↓
REST Controller  (com.example.ehealth.controller)  - handles HTTP requests only
        ↓
Service          (com.example.ehealth.service)     - business logic, Collections, Streams
        ↓
Repository       (com.example.ehealth.repository)  - JdbcTemplate + raw SQL
        ↓
MySQL            (ehealth_db)
```

## 9. Where Collections & Streams are used

- `List<Doctor>`, `List<Appointment>`, `List<Prescription>` are returned throughout
  the repository/service/controller layers — the natural type for "many rows of
  the same kind."
- **Streams** (all in `DoctorService` and `AppointmentService`):
  - `searchBySpecialization()` — `.stream().filter(...)`
  - `getDoctorsSortedByExperience()` — `.stream().sorted(Comparator...reversed())`
  - `countPendingForDoctor()` — `.stream().filter(...).count()`

## 10. Security note

Passwords are stored and compared in plain text and there is no JWT/session
mechanism — this is intentional for an academic demo project and should
**never** be used as-is for a real healthcare system.
