# Employee Management REST API

A complete Spring Boot REST API for Employee Management with JWT Authentication and Authorization.

## Features

- ✅ CRUD operations for Employee management
- ✅ JWT-based authentication and authorization
- ✅ Role-based access control (ADMIN, USER)
- ✅ H2 in-memory database
- ✅ Input validation
- ✅ Global exception handling
- ✅ RESTful API design
- ✅ Sample data initialization

## Technology Stack

- Java 17
- Spring Boot 3.2.0
- Spring Security 6
- Spring Data JPA
- H2 Database
- JWT (JSON Web Token)
- Lombok
- Maven

## Prerequisites

- JDK 17 or higher
- Maven 3.6+
- IntelliJ IDEA (or any Java IDE)

## Installation & Setup

### 1. Import Project in IntelliJ IDEA

1. Open IntelliJ IDEA
2. File → Open → Select the `employee-management-api` folder
3. IntelliJ will auto-detect it as a Maven project
4. Wait for Maven to download dependencies

### 2. Run the Application

```bash
mvn spring-boot:run
```

Or run the main class `EmployeeManagementApplication.java` from IntelliJ.

The application will start on `http://localhost:8080`

## Default Users

The application creates two default users on startup:

| Username | Password | Role |
|----------|----------|------|
| admin | admin123 | ROLE_ADMIN |
| user | user123 | ROLE_USER |

## API Endpoints

### Authentication Endpoints (Public)

#### 1. User Signup
```http
POST /api/auth/signup
Content-Type: application/json

{
  "username": "newuser",
  "password": "password123",
  "role": "USER"
}
```

#### 2. User Login
```http
POST /api/auth/login
Content-Type: application/json

    {
      "username": "admin",
      "password": "admin123"
    }
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "username": "admin",
  "role": "ROLE_ADMIN"
}
```

### Employee Endpoints (Protected)

**Note:** All employee endpoints require JWT token in the Authorization header:
```
Authorization: Bearer <your-jwt-token>
```

#### 1. Create Employee (ADMIN only)
```http
POST /api/employees
Authorization: Bearer <token>
Content-Type: application/json

{
  "firstName": "Alice",
  "lastName": "Williams",
  "email": "alice.williams@company.com",
  "department": "IT",
  "salary": 70000,
  "phoneNumber": "+1234567893",
  "jobTitle": "Senior Developer"
}
```

#### 2. Get All Employees (USER, ADMIN)
```http
GET /api/employees
Authorization: Bearer <token>
```

#### 3. Get Employee by ID (USER, ADMIN)
```http
GET /api/employees/{id}
Authorization: Bearer <token>
```

#### 4. Update Employee (ADMIN only)
```http
PUT /api/employees/{id}
Authorization: Bearer <token>
Content-Type: application/json

{
  "firstName": "Alice",
  "lastName": "Williams",
  "email": "alice.williams@company.com",
  "department": "IT",
  "salary": 75000,
  "phoneNumber": "+1234567893",
  "jobTitle": "Lead Developer"
}
```

#### 5. Delete Employee (ADMIN only)
```http
DELETE /api/employees/{id}
Authorization: Bearer <token>
```

#### 6. Get Employees by Department (USER, ADMIN)
```http
GET /api/employees/department/{department}
Authorization: Bearer <token>
```

Example: `/api/employees/department/IT`

#### 7. Search Employees (USER, ADMIN)
```http
GET /api/employees/search?term={searchTerm}
Authorization: Bearer <token>
```

Example: `/api/employees/search?term=John`

## Access Control

| Endpoint | ROLE_USER | ROLE_ADMIN |
|----------|-----------|------------|
| POST /api/employees | ❌ | ✅ |
| GET /api/employees | ✅ | ✅ |
| GET /api/employees/{id} | ✅ | ✅ |
| PUT /api/employees/{id} | ❌ | ✅ |
| DELETE /api/employees/{id} | ❌ | ✅ |
| GET /api/employees/department/{dept} | ✅ | ✅ |
| GET /api/employees/search | ✅ | ✅ |

## H2 Database Console

Access the H2 console at: `http://localhost:8080/h2-console`

**Connection Details:**
- JDBC URL: `jdbc:h2:mem:employeedb`
- Username: `sa`
- Password: `password`

## Testing with Postman/cURL

### Example cURL Commands

**1. Login:**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```

**2. Get All Employees:**
```bash
curl -X GET http://localhost:8080/api/employees \
  -H "Authorization: Bearer <your-token-here>"
```

**3. Create Employee:**
```bash
curl -X POST http://localhost:8080/api/employees \
  -H "Authorization: Bearer <your-token-here>" \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Bob",
    "lastName": "Brown",
    "email": "bob.brown@company.com",
    "department": "Marketing",
    "salary": 60000,
    "phoneNumber": "+1234567894",
    "jobTitle": "Marketing Specialist"
  }'
```

## Project Structure

```
employee-management-api/
├── src/
│   ├── main/
│   │   ├── java/com/employee/management/
│   │   │   ├── config/
│   │   │   │   ├── DataInitializer.java
│   │   │   │   └── SecurityConfig.java
│   │   │   ├── controller/
│   │   │   │   ├── AuthController.java
│   │   │   │   └── EmployeeController.java
│   │   │   ├── dto/
│   │   │   │   ├── JwtResponse.java
│   │   │   │   ├── LoginRequest.java
│   │   │   │   ├── MessageResponse.java
│   │   │   │   └── SignupRequest.java
│   │   │   ├── entity/
│   │   │   │   ├── Employee.java
│   │   │   │   └── User.java
│   │   │   ├── exception/
│   │   │   │   ├── GlobalExceptionHandler.java
│   │   │   │   └── ResourceNotFoundException.java
│   │   │   ├── repository/
│   │   │   │   ├── EmployeeRepository.java
│   │   │   │   └── UserRepository.java
│   │   │   ├── security/
│   │   │   │   ├── AuthEntryPointJwt.java
│   │   │   │   ├── JwtAuthenticationFilter.java
│   │   │   │   ├── JwtUtils.java
│   │   │   │   └── UserDetailsServiceImpl.java
│   │   │   ├── service/
│   │   │   │   ├── EmployeeService.java
│   │   │   │   └── impl/
│   │   │   │       └── EmployeeServiceImpl.java
│   │   │   └── EmployeeManagementApplication.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/ (test cases can be added here)
├── pom.xml
└── README.md
```

## Features Explained

### 1. JWT Authentication
- Login generates a JWT token valid for 24 hours
- Token must be included in Authorization header for protected endpoints
- Token contains username and is signed with a secret key

### 2. Role-Based Authorization
- Two roles: ROLE_USER (read-only) and ROLE_ADMIN (full access)
- `@PreAuthorize` annotations on controller methods enforce access control

### 3. Input Validation
- Bean validation using `@Valid` and validation annotations
- Custom validation messages for better user experience

### 4. Exception Handling
- Global exception handler for consistent error responses
- Custom exceptions for business logic errors

### 5. H2 Database
- In-memory database (resets on application restart)
- Can be changed to persistent database by modifying application.properties

## Sample Data

The application initializes with 3 sample employees:
1. John Doe - IT Department - Software Engineer
2. Jane Smith - HR Department - HR Manager
3. Mike Johnson - Finance Department - Financial Analyst

## Security Configuration

- JWT secret key is configurable in `application.properties`
- Passwords are encrypted using BCrypt
- Session management is stateless
- CSRF protection is disabled (suitable for REST APIs)

## Troubleshooting

### Port Already in Use
If port 8080 is already in use, change it in `application.properties`:
```properties
server.port=8081
```

### Database Connection Issues
Check H2 console connection settings match `application.properties`

### JWT Token Expired
Login again to get a new token (default expiry: 24 hours)

## License

This project is open-source and available for educational purposes.

## Contact

For questions or issues, please create an issue in the project repository.
