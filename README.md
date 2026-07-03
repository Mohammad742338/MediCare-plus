# MediCare+

A patient appointment management REST API built with **Spring Boot**, designed to manage the core operations of a hospital or clinic — patients, doctors, departments, appointments, medical records, and prescriptions — through a clean, structured API with centralized exception handling and consistent response formatting.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4.0.2 |
| Persistence | Spring Data JPA + Hibernate |
| Database | PostgreSQL |
| Build Tool | Maven |
| API Testing | Postman |

---

## Features

- **Patient Management** — register and manage patient records including personal details and gender
- **Doctor Management** — maintain doctor profiles linked to departments and available days
- **Department Management** — organize doctors by medical department
- **Appointment Booking** — schedule appointments between patients and doctors with conflict detection (prevents double-booking a doctor on the same day/slot)
- **Medical Records** — create and retrieve medical records linked to patient appointments
- **Prescription Management** — attach prescriptions to medical records
- **Centralized Exception Handling** — custom exceptions (`NotFoundException`, `IdNotFoundException`, `AppointmentConflictException`) caught by a global `@RestControllerAdvice` handler, returning consistent error responses
- **Standardized API Responses** — every endpoint responds inside a uniform `{ statusCode, message, data }` envelope via `ResponseStructure<T>`

---

## Architecture

### Entity Relationship

```
Department (1) ──────────< (*) Doctor
                                 │
                                 │
Patient (1) ──────────────< (*) Appointment >──── (1) Doctor
                                 │
                                 ▼
                           MedicalRecord (1) ──────< (*) Prescription
```

- A `Department` contains many `Doctor`s
- A `Doctor` has available `Day`s and a `Gender`
- A `Patient` can book many `Appointment`s, each with one `Doctor`
- Each `Appointment` has a `Status` (e.g. SCHEDULED, COMPLETED, CANCELLED)
- An `Appointment` can have one `MedicalRecord`
- A `MedicalRecord` can have many `Prescription`s

### Package Structure

```
com.arif.medicare
├── controller     → REST endpoints (Appointment, Department, Doctor, MedicalRecord, Patient, Prescription)
├── dto            → ResponseStructure<T> response wrapper
├── entity         → JPA entities (Appointment, Day, Department, Doctor, Gender, MedicalRecord, Patient, Prescription, Status)
├── exception      → Custom exceptions + GlobalExceptionHandler
├── repository     → Spring Data JPA repositories
└── service        → Business logic
```

---

## Domain Model

| Entity | Key Fields |
|---|---|
| `Patient` | id, fullName, age, gender, contact |
| `Doctor` | id, fullName, specialization, department, availableDays, gender |
| `Department` | id, name |
| `Appointment` | id, patient, doctor, appointmentDate, status |
| `MedicalRecord` | id, appointment, diagnosis, notes |
| `Prescription` | id, medicalRecord, medication, dosage |
| `Day` | id, dayName (available days for doctors) |
| `Gender` | id, genderType |
| `Status` | id, statusType (appointment status) |

---

## API Reference

### Patients

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/patients` | Register a new patient |
| GET | `/api/patients` | Get all patients |
| GET | `/api/patients/{id}` | Get patient by ID |
| PUT | `/api/patients/{id}` | Update patient details |
| DELETE | `/api/patients/{id}` | Delete a patient |

### Doctors

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/doctors` | Add a new doctor |
| GET | `/api/doctors` | Get all doctors |
| GET | `/api/doctors/{id}` | Get doctor by ID |
| PUT | `/api/doctors/{id}` | Update doctor details |
| DELETE | `/api/doctors/{id}` | Delete a doctor |

### Departments

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/departments` | Create a department |
| GET | `/api/departments` | Get all departments |
| GET | `/api/departments/{id}` | Get department by ID |
| PUT | `/api/departments/{id}` | Update department |
| DELETE | `/api/departments/{id}` | Delete department |

### Appointments

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/appointments` | Book a new appointment |
| GET | `/api/appointments` | Get all appointments |
| GET | `/api/appointments/{id}` | Get appointment by ID |
| GET | `/api/appointments/patient/{patientId}` | Get appointments by patient |
| GET | `/api/appointments/doctor/{doctorId}` | Get appointments by doctor |
| PUT | `/api/appointments/{id}` | Update appointment |
| DELETE | `/api/appointments/{id}` | Cancel/delete appointment |

### Medical Records

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/medical-records` | Create a medical record |
| GET | `/api/medical-records/{id}` | Get medical record by ID |
| GET | `/api/medical-records/appointment/{appointmentId}` | Get record by appointment |
| PUT | `/api/medical-records/{id}` | Update medical record |

### Prescriptions

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/prescriptions` | Add a prescription |
| GET | `/api/prescriptions/{id}` | Get prescription by ID |
| GET | `/api/prescriptions/record/{recordId}` | Get prescriptions by medical record |
| PUT | `/api/prescriptions/{id}` | Update prescription |
| DELETE | `/api/prescriptions/{id}` | Delete prescription |

> **Note:** Exact endpoint paths may vary — refer to the controller classes for the authoritative URL mappings.

---

## Error Handling

All errors are returned in the same standard envelope as successful responses:

```json
{
    "statusCode": 404,
    "message": "Doctor not found with ID: 5",
    "data": null
}
```

| Exception | HTTP Status | Trigger |
|---|---|---|
| `NotFoundException` | 404 | Requested resource doesn't exist |
| `IdNotFoundException` | 404 | Resource lookup by ID failed |
| `AppointmentConflictException` | 409 | Doctor already has an appointment in the requested slot |
| Any unhandled exception | 500 | Safety-net fallback |

---

## Getting Started

### Prerequisites

- Java 21
- Maven
- PostgreSQL running locally
- Eclipse IDE (or any IDE with Maven support)
- Postman for API testing

### 1. Clone the repository

```bash
git clone https://github.com/Mohammad742338/medicare-plus.git
```

### 2. Import into Eclipse

`File → Import → Maven → Existing Maven Projects` → select the cloned folder → ensure `pom.xml` is checked → `Finish`.

### 3. Create the database

```sql
CREATE DATABASE medicare_db;
```
(or whatever database name is configured in your `application.properties`)

### 4. Configure `application.properties`

Located at `src/main/resources/application.properties`. Update credentials to match your local PostgreSQL setup:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/medicare_db
spring.datasource.username=postgres
spring.datasource.password=YOUR_PASSWORD
```

### 5. Run the application

In Eclipse: right-click the project → `Run As → Spring Boot App`.

The API starts on `http://localhost:8080`.

### 6. Test with Postman

Example — register a patient:

```http
POST http://localhost:8080/api/patients
Content-Type: application/json

{
    "fullName": "John Doe",
    "age": 35,
    "contact": "9876543210"
}
```

---

## Future Improvements

- Add JWT-based authentication and role-based access (Admin, Doctor, Patient roles)
- Add pagination to list endpoints
- Add appointment reminder notifications
- Add integration tests with Testcontainers
- Build a frontend dashboard for appointment management

---

## License

This project was built for educational and portfolio purposes.
