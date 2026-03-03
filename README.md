# Leave Management System (LMS) Prototype

A Spring Boot web application implementing a Leave Management System with leave application, approval workflow, and leave balance tracking.

## Features

### Feature 1: Leave Application
- Employees can apply for Annual or Sick leave
- Validates dates, checks leave balance before submission
- Leave requests are created with PENDING status

### Feature 2: Leave Approval Workflow
- Managers can Approve or Reject pending leave requests
- Approving a leave deducts from the employee's leave balance
- Rejecting a leave keeps the balance unchanged
- Cannot approve/reject already processed leaves

### Additional Features
- Leave balance calculation and tracking
- Employee management with default leave allocations
- REST API endpoints for all operations
- Web UI dashboard (accessible at http://localhost:8080)
- H2 in-memory database (no external DB setup needed)

## Tech Stack
- Java 17
- Spring Boot 3.2.5
- Spring Data JPA
- H2 Database (in-memory)
- Thymeleaf + HTML/CSS/JavaScript (Frontend)
- JUnit 5 (Testing)

## How to Run

### Prerequisites
- Java 17+ installed
- Maven (or use included Maven wrapper)

### Steps

1. Navigate to the project folder:
   ```
   cd LMS1
   ```

2. Build and run:
   ```
   ./mvnw spring-boot:run
   ```
   Or on Windows:
   ```
   mvnw.cmd spring-boot:run
   ```

3. Open browser: http://localhost:8080

4. H2 Console (optional): http://localhost:8080/h2-console
   - JDBC URL: `jdbc:h2:mem:lms_db`
   - Username: `sa`
   - Password: (empty)

## How to Run Tests

```
./mvnw test
```

This runs:
- **Unit Tests** (LeaveServiceTest): 16 test cases covering leave balance calculation, leave application, and approval workflow
- **Integration Tests** (LeaveIntegrationTest): 9 test cases testing REST API endpoints with database

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /api/leaves | Apply for leave |
| GET | /api/leaves | Get all leave requests |
| GET | /api/leaves/pending | Get pending requests |
| PUT | /api/leaves/{id}/approve | Approve a leave |
| PUT | /api/leaves/{id}/reject | Reject a leave |
| GET | /api/employees | Get all employees |
| POST | /api/employees | Add new employee |
| GET | /api/employees/{id}/balance/{type} | Get leave balance |

## Sample Data

The application pre-loads 4 sample employees on startup:
- Mosa (Engineering) - 21 annual, 10 sick days
- Thabo (Human Resources) - 21 annual, 10 sick days
- Lerato (Finance) - 21 annual, 10 sick days
- Sipho (Marketing) - 21 annual, 10 sick days

## Project Structure

```
LMS1/
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/com/lms1/
│   │   │   ├── Lms1Application.java          (Main class)
│   │   │   ├── DataInitializer.java           (Sample data loader)
│   │   │   ├── controller/
│   │   │   │   ├── LeaveController.java       (Leave REST API)
│   │   │   │   └── EmployeeController.java    (Employee REST API)
│   │   │   ├── model/
│   │   │   │   ├── Employee.java              (Employee entity)
│   │   │   │   └── LeaveRequest.java          (Leave request entity)
│   │   │   ├── repository/
│   │   │   │   ├── EmployeeRepository.java    (Employee DB access)
│   │   │   │   └── LeaveRepository.java       (Leave DB access)
│   │   │   └── service/
│   │   │       ├── EmployeeService.java       (Employee business logic)
│   │   │       └── LeaveService.java          (Leave business logic)
│   │   └── resources/
│   │       ├── application.properties         (App configuration)
│   │       └── static/
│   │           └── index.html                 (Web UI)
│   └── test/
│       ├── java/com/lms1/
│       │   ├── Lms1ApplicationTests.java      (Context test)
│       │   ├── service/
│       │   │   └── LeaveServiceTest.java      (Unit tests - 16 cases)
│       │   └── integration/
│       │       └── LeaveIntegrationTest.java  (Integration tests - 9 cases)
│       └── resources/
│           └── application.properties         (Test configuration)
└── README.md
```
