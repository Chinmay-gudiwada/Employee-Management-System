# Employee Management System

A full-stack Employee Management System built using **Java, Spring Boot, React, and MySQL**. The application provides secure employee authentication, role-based authorization, and employee record management through REST APIs.

## Overview

The application supports two types of users:

- **ADMIN:** Can create, view, update, and delete employee records.
- **USER:** Can log in and access employee information according to their permissions.

The backend uses Spring Security and JWT-based authentication to secure REST APIs. Refresh tokens are managed using secure HttpOnly cookies, with token rotation and revocation.

## Application Screenshots

### 1. Login Page

<img width="1797" height="892" alt="Login Page" src="https://github.com/user-attachments/assets/aec8a3bc-7f17-474f-8e27-8b189c1910cf" />

### 2. User Dashboard

<img width="1165" height="797" alt="User Dashboard" src="https://github.com/user-attachments/assets/f563f0ba-6537-4116-875c-4e9ab0e8b799" />

### 3. Admin Dashboard

<img width="1282" height="917" alt="Admin Dashboard" src="https://github.com/user-attachments/assets/7ed78318-d395-41d7-850b-babdb71ec7ff" />

### 4. Create Employee for Admin Dashboard

<img width="836" height="773" alt="image" src="https://github.com/user-attachments/assets/4da99afe-bb80-43d9-bffb-eb3036e1a5ce" />


### 5. Register Employee

<img width="822" height="677" alt="Register Employee" src="https://github.com/user-attachments/assets/587a08cb-e0b4-44a6-a3b4-25e40dfe1b05" />

## Technologies Used

### Backend
- Java 21
- Spring Boot
- Spring Security
- Spring Data JPA
- Hibernate
- MySQL
- JWT (JSON Web Token)
- Maven
- JUnit 5
- Mockito

### Frontend
- React
- JavaScript
- Vite
- HTML
- CSS

### Development Tools
- Visual Studio Code
- Postman
- MySQL Workbench
- Git and GitHub

## Features

### 1. Authentication and Authorization

- Employee registration and login.
- Password hashing using BCrypt.
- JWT-based access token authentication.
- Refresh token authentication using HttpOnly cookies.
- Refresh token rotation.
- Refresh token storage using SHA-256 hashing.
- Refresh token revocation during logout.
- Stateless authentication using Spring Security.
- Role-based authorization for ADMIN and USER.
- Protected REST API endpoints.

### 2. Employee Management

- Create employee records.
- Retrieve employee information.
- Update employee details.
- Delete employee records.
- Employee profile retrieval.
- Role-based access to employee operations.

### 3. Validation and Exception Handling

- Request validation using Jakarta Bean Validation.
- Email format validation.
- Required field validation.
- Salary validation.
- Password length validation.
- Duplicate email prevention.
- Centralized exception handling using `@RestControllerAdvice`.
- Meaningful HTTP status codes and error responses.

### 4. Frontend

- React-based user interface.
- Registration and login pages.
- Role-based dashboards.
- Admin employee management interface.
- Employee details view.
- Create, update, and delete operations.
- Authentication-aware API requests.
- Automatic access token refresh when expired.
- Logout functionality.

### 5. Testing

- Service-layer unit tests using JUnit 5 and Mockito.
- Mocking repository and security dependencies.
- Testing registration and login scenarios.
- Testing employee CRUD operations.
- Testing validation and exception scenarios.

## Application Architecture

The application follows a layered backend architecture.

```text
React Frontend
      |
      | HTTP Requests / REST APIs
      |
Spring Security
      |
JWT Authentication Filter
      |
Controller Layer
      |
Service Layer
      |
Repository Layer
      |
MySQL Database
```

### Backend Layers

| Layer | Responsibility |
|---|---|
| Controller | Handles HTTP requests and responses |
| Service | Implements business logic |
| Repository | Performs database operations |
| Entity | Represents database tables |
| DTO | Transfers request and response data |
| Security | Handles authentication and authorization |
| Exception | Handles application errors |

## Authentication Flow

1. The employee registers with their details.
2. The password is hashed using BCrypt before storing it in the database.
3. During login, the submitted credentials are verified.
4. The backend generates a JWT access token and a refresh token.
5. The access token is used to access protected APIs.
6. The refresh token is stored securely in an HttpOnly cookie, while its hash is stored in the database.
7. When the access token expires, the frontend requests a new access token using the refresh token.
8. The refresh token is rotated to improve security.
9. During logout, the refresh token is revoked.

## Project Structure

```text
Employee-Management-System/
│
├── Backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/employee/
│   │   │   │   ├── Controller/
│   │   │   │   ├── Service/
│   │   │   │   ├── Repository/
│   │   │   │   ├── Entity/
│   │   │   │   ├── DTO/
│   │   │   │   ├── Security/
│   │   │   │   └── Exception/
│   │   │   └── resources/
│   │   │       └── application.properties
│   │   │
│   │   └── test/
│   │       └── java/com/example/employee/
│   │
│   ├── .env.example
│   ├── pom.xml
│   └── mvnw.cmd
│
├── Frontend/
│   └── employeemanagement/
│       ├── src/
│       ├── public/
│       ├── package.json
│       └── vite.config.js
│
├── .gitignore
└── README.md
```

## Prerequisites

Install the following before running the application:

- Java 21 or compatible JDK.
- Maven.
- Node.js and npm.
- MySQL Server.
- Git.

## Setup and Installation

### 1. Clone the Repository

```bash
git clone https://github.com/Chinmay-gudiwada/Employee-Management-System.git
```

Navigate to the project:

```bash
cd Employee-Management-System
```

### 2. Database Configuration

Create the MySQL database:

```sql
CREATE DATABASE employeedb;
```

### 3. Backend Configuration

Navigate to the backend directory:

```bash
cd Backend
```

Create a local `.env` file using `.env.example` as a reference.

Configure the following environment variables:

```properties
DB_URL=jdbc:mysql://localhost:3306/employeedb
DB_USERNAME=your_username
DB_PASSWORD=your_password
JWT_SECRET=your_base64_jwt_secret
```

The backend reads these values through environment variables. Spring Boot does not automatically load `.env` files, so export the variables into your terminal environment before starting the application.

For Windows PowerShell, load the `.env` file using:

```powershell
Get-Content .env | ForEach-Object {
    $line = $_.Trim()
    if ($line -and -not $line.StartsWith('#')) {
        $parts = $line -split '=', 2
        if ($parts.Count -eq 2) {
            [Environment]::SetEnvironmentVariable(
                $parts[0].Trim(),
                $parts[1].Trim(),
                'Process'
            )
        }
    }
}
```

Run the Spring Boot application:

```bash
mvn spring-boot:run
```

Backend default URL:

```text
http://localhost:8080
```

### 4. Frontend Configuration

Open another terminal and navigate to:

```bash
cd Frontend/employeemanagement
```

Install dependencies:

```bash
npm install
```

Start the React development server:

```bash
npm run dev
```

Frontend default URL:

```text
http://localhost:5173
```

## Running Backend Tests

Navigate to the Backend directory and execute:

```bash
mvn clean test
```

The test suite includes service-layer tests using JUnit 5 and Mockito.

## Test Results

The backend test suite was executed successfully using Maven, JUnit 5, and Mockito.

### Test Summary

| Test Class | Tests | Passed | Failed |
|---|---:|---:|---:|
| EmployeeApplicationTests | 1 | 1 | 0 |
| EmployeeServiceTests | 18 | 18 | 0 |
| **Total** | **19** | **19** | **0** |

<img width="1220" height="297" alt="image" src="https://github.com/user-attachments/assets/b85bc75d-0e6d-45c6-a768-9245528de4de" />

**Execution Status: BUILD SUCCESS**

- Total Tests: 19
- Passed: 19
- Failed: 0
- Errors: 0
- Skipped: 0

All 19 tests passed successfully with zero failures or errors.

## Security Considerations

- Passwords are stored as BCrypt hashes.
- JWT access tokens are validated using a custom security filter.
- Refresh tokens are stored as hashes in the database.
- Refresh tokens are delivered through HttpOnly cookies.
- Role-based authorization restricts protected operations.
- Database credentials and JWT secrets are supplied through environment variables.
- Actual `.env` files must never be committed to version control.

## Future Enhancements

- Deploy the frontend and backend.
- Add pagination and sorting.
- Add integration testing.
- Improve application UI and responsiveness.
- Add API documentation using Swagger/OpenAPI.

## Author

**Chinmay Gudiwada**

Full-stack Employee Management System developed as a hands-on project to strengthen practical knowledge of Java, Spring Boot, REST APIs, Spring Security, React, and MySQL.
