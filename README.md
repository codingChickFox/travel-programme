# Travel Manager

A comprehensive travel management application built with Java Spring Boot and React for organizing travels, managing travelers, and tracking expenses.

## Features

- **Travel Groups**: Organize travels by groups (friends, family, etc.)
- **Travels**: Create and manage travel plans with destinations and dates
- **Travelers**: Track personal information including email, phone, date of birth, passport, and ID card details
- **Expenses**: Manage travel expenses by category (flight, hotel, car rental, food, etc.) and split costs among travelers
- **✈️ Flight Cost Management**: Add flight costs with automatic split distribution among travelers, support for manual overrides, and auto-adjustment (see [docs/FLIGHT_COST_FEATURE.md](docs/FLIGHT_COST_FEATURE.md))
- **Authentication**: Keycloak integration ready with Google authentication support (configurable)
- **🔒 Data Encryption**: Personal data (email, phone, passport, ID card) encrypted at rest using AES-256 (see [docs/ENCRYPTION.md](docs/ENCRYPTION.md))
- **🔐 Role-Based Access Control**: Admin and User roles with fine-grained permissions (see [docs/ROLES_AND_ACCESS.md](docs/ROLES_AND_ACCESS.md))
- **🐋 Docker Deployment**: Automated Docker image builds on merge to main branch with configurable settings (see [docs/BUILD_PIPELINE.md](docs/BUILD_PIPELINE.md))

## Technology Stack

### Backend
- Java 17
- Spring Boot 3.1.5
- Spring Data JPA
- Spring Security with OAuth2 Resource Server
- PostgreSQL
- Maven

### Frontend
- React 18
- React Router
- Axios
- Modern CSS

### Infrastructure
- Docker & Docker Compose
- Keycloak 22.0.5
- PostgreSQL 15

## Prerequisites

- Java 17 or higher
- Node.js 18 or higher
- Docker and Docker Compose
- Maven (optional, uses Maven wrapper)

## Getting Started

### 1. Start Infrastructure Services

Start PostgreSQL and Keycloak using Docker Compose:

```bash
docker compose up -d
```

Or if using older Docker Compose v1:
```bash
docker-compose up -d
```

This will start:
- PostgreSQL on port 5432 (with databases: `travelmanager` and `keycloak`)
- Keycloak on port 8080

### 2. Configure Keycloak (Optional)

Access Keycloak at http://localhost:8080 with admin/admin credentials:

1. Create a new realm named `travel-manager`
2. Create a client for the backend API
3. Configure Google Identity Provider (optional)
4. Update `application.yml` with the correct issuer URI if needed

**Note**: For development, the backend is configured to allow all requests without authentication. To enable OAuth2, uncomment the OAuth2 configuration in `SecurityConfig.java`.

### 3. Start Backend Application

```bash
cd backend
./mvnw spring-boot:run
```

Or on Windows:
```bash
cd backend
mvnw.cmd spring-boot:run
```

The backend API will be available at http://localhost:8081/api

**API Documentation**: Once the backend is running, you can access the interactive Swagger UI documentation at:
- **Swagger UI**: http://localhost:8081/api/swagger-ui/index.html
- **OpenAPI JSON**: http://localhost:8081/api/v3/api-docs

### 4. Install Frontend Dependencies

```bash
cd frontend
npm install
```

### 5. Start Frontend Application

```bash
cd frontend
npm start
```

The frontend will be available at http://localhost:3000

## Application Preview

### Interactive API Documentation (Swagger UI)

The application includes comprehensive API documentation with an interactive interface:

![Swagger UI](https://github.com/user-attachments/assets/8433a4d9-8c47-4762-96eb-41350044e5e2)

Access at: http://localhost:8081/api/swagger-ui/index.html (after starting the backend)

## Project Structure

```
travel-programme/
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/travelmanager/
│   │   │   │   ├── config/          # Security and configuration
│   │   │   │   ├── controller/      # REST controllers
│   │   │   │   ├── dto/             # Data Transfer Objects
│   │   │   │   ├── entity/          # JPA entities
│   │   │   │   ├── repository/      # Data repositories
│   │   │   │   └── service/         # Business logic
│   │   │   └── resources/
│   │   │       └── application.yml  # Application configuration
│   │   └── test/                    # Test files
│   └── pom.xml                      # Maven configuration
├── frontend/
│   ├── public/                      # Static files
│   ├── src/
│   │   ├── components/              # React components
│   │   ├── services/                # API services
│   │   ├── App.js                   # Main App component
│   │   └── index.js                 # Application entry point
│   └── package.json                 # NPM configuration
└── docker-compose.yml               # Docker services configuration
```

## Documentation

Comprehensive documentation is available in the [`docs/`](docs/) folder:

### Getting Started
- **[Quick Start Guide](docs/QUICKSTART.md)** - Get the application running in 5 minutes
- **[Keycloak Setup](docs/KEYCLOAK_SETUP.md)** - Configure authentication with Keycloak and Google OAuth

### API & Database
- **[API Documentation](docs/API.md)** - Complete REST API reference and endpoint documentation
- **[Database Schema](docs/DATABASE_SCHEMA.md)** - Database entities and relationships
- **[Database Migrations](docs/DATABASE_MIGRATIONS.md)** - Managing database schema changes

### Security & Data Protection
- **[Security Guide](docs/SECURITY.md)** - Security best practices and production considerations
- **[Data Encryption](docs/ENCRYPTION.md)** - AES-256 encryption for sensitive personal data
- **[Roles & Access Control](docs/ROLES_AND_ACCESS.md)** - Role-based access control (RBAC) implementation

### Development & Implementation
- **[Localization Guide](docs/LOCALIZATION_GUIDE.md)** - Portuguese formatting for dates, numbers, and currency
- **[Implementation Summary](docs/IMPLEMENTATION_SUMMARY.md)** - Complete implementation overview and architecture
- **[Quality & Security Implementation](docs/QUALITY_SECURITY_IMPLEMENTATION.md)** - Code quality and security measures
- **[Travel Form Changes](docs/TRAVEL_FORM_CHANGES.md)** - Travel form implementation details
- **[Travel Info Implementation](docs/TRAVEL_INFO_IMPLEMENTATION.md)** - Travel information feature details
- **[Flight Cost Feature](docs/FLIGHT_COST_FEATURE.md)** - Flight cost management with automatic split distribution

### Testing & CI/CD
- **[Backend Tests](backend/TEST_DOCUMENTATION.md)** - Backend testing documentation (unit, integration, E2E)
- **[Frontend Tests](frontend/CYPRESS_TESTING.md)** - Cypress E2E testing documentation
- **[CI/CD Pipeline](docs/CI_CD_PIPELINE.md)** - GitHub Actions pipeline for PR validation
- **[Build Pipeline](docs/BUILD_PIPELINE.md)** - Docker image building and deployment

## Development

### Backend Development

The backend uses Spring Boot DevTools for hot reload during development. Make changes to Java files and the application will automatically restart.

### Frontend Development

The frontend uses React's hot module replacement. Changes to React components will be reflected immediately without page reload.

### Database

The application uses PostgreSQL with Liquibase for database migrations. The database schema is managed through versioned migration scripts, ensuring consistent and reliable database changes across environments.

#### Database Migrations

Liquibase automatically applies migrations on application startup. Migration files are located in `backend/src/main/resources/db/changelog/`.

To create a new migration:

1. Create a new changeset file in `backend/src/main/resources/db/changelog/changes/`
2. Add the changeset to `db.changelog-master.yaml`
3. Start the application - Liquibase will automatically apply the new migration

**Note**: In development, Hibernate validation mode (`ddl-auto: validate`) ensures the entity models match the database schema without making automatic changes.

## Testing

### Backend Tests

The backend implements a comprehensive test pyramid with unit, integration, and end-to-end tests.

**Run all tests:**
```bash
cd backend
mvn test
```

**Run specific test types:**
```bash
# Unit tests only
mvn test -Dtest=*ServiceTest

# Integration tests only
mvn test -Dtest=*IntegrationTest

# End-to-end tests only
mvn test -Dtest=*E2ETest
```

**Test Coverage:**
- **Unit Tests**: Service layer tests with mocked dependencies (JUnit + Mockito)
- **Integration Tests**: Controller tests with MockMvc and H2 database
- **E2E Tests**: Complete API workflow tests with REST Assured

See [Backend Test Documentation](backend/TEST_DOCUMENTATION.md) for detailed information.

### Frontend Tests

**Unit/Component Tests:**
```bash
cd frontend
npm test
```

**Cypress E2E Tests:**

Prerequisites: Backend API must be running on `http://localhost:8081/api` and frontend on `http://localhost:3000`.

```bash
# Interactive mode
npm run cypress:open

# Headless mode
npm run test:e2e

# With browser visible
npm run test:e2e:headed
```

**Test Coverage:**
- Home page functionality
- Navigation and routing
- Travel Groups CRUD operations
- Travels management
- API mocking and error handling

See [Cypress Testing Documentation](frontend/CYPRESS_TESTING.md) for detailed information.

## Building for Production

### Standard Build

#### Backend
```bash
cd backend
./mvnw clean package
java -jar target/travel-manager-backend-1.0.0-SNAPSHOT.jar
```

#### Frontend
```bash
cd frontend
npm run build
```

The production build will be in the `frontend/build` directory.

### Docker Build

Docker images are automatically built when code is merged to the main branch via GitHub Actions. See [Build Pipeline Documentation](docs/BUILD_PIPELINE.md) for details.

#### Build Locally

```bash
# Build backend image
docker build -t travel-manager-backend:latest ./backend

# Build frontend image
docker build -t travel-manager-frontend:latest ./frontend
```

#### Run with Docker Compose

```bash
# Using production compose file
docker compose -f docker-compose.prod.yml up -d
```

**Configuration**: Set environment variables in a `.env` file. See `.env.example` files in backend and frontend directories for available options.

## Security

### Data Encryption
Personal data is encrypted at rest using AES-256:
- Email addresses, phone numbers, passport numbers, and ID card numbers are automatically encrypted before storage
- Encryption key must be set via `ENCRYPTION_SECRET_KEY` environment variable in production
- See [docs/ENCRYPTION.md](docs/ENCRYPTION.md) for detailed documentation

### Dependency Updates
Automated dependency updates are managed by Dependabot:
- Weekly security and version updates for Maven dependencies (backend)
- Weekly updates for npm packages (frontend)
- Docker image updates
- Configuration: [.github/dependabot.yml](.github/dependabot.yml)

### Development Mode
The application is configured to allow all API requests without authentication for development purposes.

### Production Mode
To enable OAuth2 authentication:

1. Configure Keycloak realm and client
2. Update `application.yml` with correct OAuth2 settings
3. Uncomment OAuth2 resource server configuration in `SecurityConfig.java`
4. Implement authentication in the React frontend
5. Set `ENCRYPTION_SECRET_KEY` environment variable for data encryption

## License

This project is available under the MIT License.

## Contributing

Contributions are welcome! Please feel free to submit a Pull Request.