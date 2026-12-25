# Employee Management System

A full-stack Employee Management System built using Spring Boot, React, and MySQL. The application provides secure authentication, role-based access control, and employee record management.

## Technologies Used

### Backend
- Java 21
- Spring Boot
- Spring Security
- Spring Data JPA / Hibernate
- MySQL
- JWT Authentication
- Maven
- JUnit and Mockito

### Frontend
- React
- JavaScript
- Vite
- HTML and CSS

## Features

### Authentication and Security
- Employee registration and login
- Password encryption using BCrypt
- JWT-based access token authentication
- Refresh token management using HttpOnly cookies
- Refresh token rotation and revocation
- Role-based authorization (ADMIN and USER)
- Protected REST APIs

### Employee Management
- Create employee records
- View employee details
- Update employee information
- Delete employee records
- Input validation
- Duplicate email prevention

### Error Handling
- Global exception handling
- Validation error responses
- Appropriate HTTP status codes

## Project Structure

```text
Employee-Management-System/
├── Backend/
│   ├── src/
│   ├── pom.xml
│   └── .env.example
├── Frontend/
│   └── employeemanagement/
│       ├── src/
│       ├── package.json
│       └── ...
├── .gitignore
└── README.md
```

## Configuration

The backend requires the following environment variables:

```properties
DB_URL=jdbc:mysql://localhost:3306/employeedb
DB_USERNAME=your_username
DB_PASSWORD=your_password
JWT_SECRET=your_base64_jwt_secret
```

Create a local `.env` file using `.env.example` as a reference. Do not commit actual credentials or secrets.

## Running the Application

### Backend

1. Navigate to the Backend directory.
2. Configure the required environment variables.
3. Run:

```bash
mvn spring-boot:run
```

### Frontend

1. Navigate to the React application directory.
2. Install dependencies:

```bash
npm install
```

3. Start the development server:

```bash
npm run dev
```

## Testing

Run backend tests using:

```bash
mvn clean test
```

## Future Improvements

- Deploy backend and frontend
- Add pagination and sorting
- Add integration testing
- Improve application UI and user experience
