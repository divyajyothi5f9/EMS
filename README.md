# 🏢 Employee Management System (EMS) — Java Spring Boot

A production-ready **REST API backend** for the Employee Management System, built with **Spring Boot 3**, **JPA/Hibernate**, and **MySQL**.

Designed to pair with the [React JS frontend](../README.md) to deliver a full-stack EMS application.

---

## 📁 Project Structure

```
ems-java/
├── src/
│   ├── main/
│   │   ├── java/com/ems/
│   │   │   ├── EmployeeManagementSystemApplication.java  ← Entry point
│   │   │   ├── controller/
│   │   │   │   └── EmployeeController.java               ← REST endpoints
│   │   │   ├── service/
│   │   │   │   ├── EmployeeService.java                  ← Interface
│   │   │   │   └── EmployeeServiceImpl.java              ← Business logic
│   │   │   ├── repository/
│   │   │   │   └── EmployeeRepository.java               ← JPA queries
│   │   │   ├── model/
│   │   │   │   └── Employee.java                         ← JPA Entity
│   │   │   ├── dto/
│   │   │   │   ├── EmployeeDTO.java                      ← Request/Response
│   │   │   │   └── ApiResponse.java                      ← Wrapper
│   │   │   ├── exception/
│   │   │   │   ├── EmployeeNotFoundException.java
│   │   │   │   ├── DuplicateEmployeeException.java
│   │   │   │   └── GlobalExceptionHandler.java
│   │   │   └── config/
│   │   │       └── CorsConfig.java                       ← CORS for React
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/ems/
│           └── EmployeeServiceTest.java                  ← Unit tests
└── pom.xml
```

---

## 🚀 Tech Stack

| Layer       | Technology                   |
|-------------|------------------------------|
| Language    | Java 17                      |
| Framework   | Spring Boot 3.2              |
| ORM         | Spring Data JPA / Hibernate  |
| Database    | MySQL 8                      |
| Validation  | Jakarta Bean Validation      |
| Build Tool  | Maven                        |
| Test        | JUnit 5 + Mockito            |
| Utilities   | Lombok                       |

---

## ⚙️ Setup & Run

### Prerequisites
- Java 17+
- Maven 3.8+
- MySQL 8

### 1. Clone the repository
```bash
git clone https://github.com/your-username/employee-management-system.git
cd employee-management-system/ems-java
```

### 2. Create the MySQL database
```sql
CREATE DATABASE ems_db;
```

### 3. Configure credentials
Edit `src/main/resources/application.properties`:
```properties
spring.datasource.username=your_mysql_username
spring.datasource.password=your_mysql_password
```

### 4. Run the application
```bash
mvn spring-boot:run
```

The API will start at: `http://localhost:8080/api`

---

## 📡 API Endpoints

### Employee CRUD

| Method | Endpoint                      | Description              |
|--------|-------------------------------|--------------------------|
| POST   | `/api/employees`              | Create new employee      |
| GET    | `/api/employees`              | Get all employees        |
| GET    | `/api/employees/{id}`         | Get employee by DB id    |
| GET    | `/api/employees/emp/{empId}`  | Get employee by EMP ID   |
| PUT    | `/api/employees/{id}`         | Update employee          |
| DELETE | `/api/employees/{id}`         | Delete employee          |

### Search & Filter

| Method | Endpoint                          | Description              |
|--------|-----------------------------------|--------------------------|
| GET    | `/api/employees/search?keyword=`  | Keyword search           |
| GET    | `/api/employees/filter`           | Combined filters         |
| GET    | `/api/employees/department/{dept}`| Filter by department     |
| GET    | `/api/employees/departments`      | List all departments     |
| GET    | `/api/employees/stats`            | Count stats              |

### Filter Query Params
```
GET /api/employees/filter
  ?keyword=alice
  &department=Technology
  &minSalary=50000
  &maxSalary=100000
  &startDate=2023-01-01
  &endDate=2024-12-31
```

---

## 📋 Request & Response Examples

### Create Employee
**POST** `/api/employees`
```json
{
  "employeeId": "EMP001",
  "name": "Alice Roy",
  "email": "alice@company.com",
  "phone": "9876543210",
  "department": "Technology",
  "designation": "Software Engineer",
  "salary": 75000.00,
  "dateOfJoining": "2023-06-01"
}
```

**Response 201 Created:**
```json
{
  "success": true,
  "message": "Employee created successfully",
  "data": {
    "id": 1,
    "employeeId": "EMP001",
    "name": "Alice Roy",
    "email": "alice@company.com",
    "phone": "9876543210",
    "department": "Technology",
    "designation": "Software Engineer",
    "salary": 75000.00,
    "dateOfJoining": "2023-06-01",
    "createdAt": "2024-01-15T10:30:00",
    "updatedAt": "2024-01-15T10:30:00"
  },
  "timestamp": "2024-01-15T10:30:00"
}
```

### Validation Error (400)
```json
{
  "success": false,
  "message": "Validation failed. Please correct the highlighted fields.",
  "data": {
    "email": "Must be a valid email address",
    "phone": "Phone must be exactly 10 digits",
    "salary": "Salary must be greater than 0"
  }
}
```

---

## ✅ Validation Rules

| Field           | Rule                                      |
|-----------------|-------------------------------------------|
| Employee ID     | Required, 3–20 characters, unique         |
| Name            | Required, 2–100 characters                |
| Email           | Required, valid email format, unique       |
| Phone           | Required, exactly 10 digits               |
| Department      | Required                                  |
| Designation     | Required                                  |
| Salary          | Required, must be > 0                     |
| Date of Joining | Required, must be today or in the past    |

---

## 🧪 Run Tests
```bash
mvn test
```

---

## 🔗 Connect with React Frontend

In your React app, set the base URL:
```javascript
const API_BASE = "http://localhost:8080/api/employees";
```

CORS is pre-configured to allow `http://localhost:3000`.

---

## 📄 License
MIT License — free to use for educational and commercial projects.
