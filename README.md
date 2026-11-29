# College Leave Management System

A web-based College Leave Management System built using Spring Boot, React, PostgreSQL, and Keycloak. The application provides secure role-based authentication and manages student leave requests through Admin and Student accounts.

## Features

### Authentication and Authorization

- Keycloak-based authentication.
- JWT token validation using Spring Security.
- Role-based access control (ADMIN and STUDENT).
- Secure user provisioning through Keycloak.
- Stateless authentication.

### Admin Features

- Admin account provisioning.
- Create student accounts.
- Assign STUDENT roles automatically.
- View and manage student leave requests.
- Approve or reject leave requests.

### Student Features

- Secure student login.
- Student profile provisioning.
- Submit leave requests.
- View and manage leave requests according to available permissions.

## Technology Stack

| Component | Technology |
|---|---|
| Frontend | React, Vite |
| Backend | Java 17, Spring Boot |
| Security | Spring Security, Keycloak |
| Authentication | OAuth2 Resource Server, JWT |
| Database | PostgreSQL 17 |
| ORM | Spring Data JPA, Hibernate |
| API Documentation | Swagger / OpenAPI |
| Containerization | Docker, Docker Compose |

## Project Structure

```text
college-leave-management/
│
├── backend/
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── com/college/leavemanagement/
│   │       │       ├── config/
│   │       │       ├── controller/
│   │       │       ├── dto/
│   │       │       ├── entity/
│   │       │       ├── repository/
│   │       │       └── service/
│   │       └── resources/
│   ├── Dockerfile
│   └── pom.xml
│
├── frontend/
│   ├── src/
│   ├── public/
│   ├── Dockerfile
│   └── package.json
│
├── keycloak/
│   └── realm-import/
│       └── campusleave-realm.json
│
├── .env.example
├── .gitignore
├── docker-compose.yml
└── README.md
```

## Prerequisites

Install the following software:

- Java 17
- Node.js and npm
- Docker Desktop
- Git

## Environment Configuration

### 1. Clone the Repository

Replace the placeholder with your actual GitHub repository URL.

```bash
git clone YOUR_GITHUB_REPOSITORY_URL
cd college-leave-management
```

### 2. Create the Environment File

Run this command in PowerShell:

```powershell
Copy-Item .env.example .env
```

### 3. Configure Environment Variables

Open the `.env` file and configure the required values:

```dotenv
DB_PASSWORD=your_database_password

KEYCLOAK_ADMIN_PASSWORD=your_keycloak_admin_password
KEYCLOAK_SERVER_URL=http://localhost:8180
KEYCLOAK_REALM=campusleave
KEYCLOAK_ADMIN_CLIENT_ID=your_admin_client_id
KEYCLOAK_ADMIN_CLIENT_SECRET=your_admin_client_secret

BOOTSTRAP_ADMIN_ENABLED=false
BOOTSTRAP_ADMIN_FIRST_NAME=Application
BOOTSTRAP_ADMIN_LAST_NAME=Admin
BOOTSTRAP_ADMIN_EMAIL=admin@example.com
BOOTSTRAP_ADMIN_PASSWORD=change_this_password
```

