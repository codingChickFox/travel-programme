# Quick Start Guide

Get the Travel Manager application running in 5 minutes!

## Prerequisites

- Java 17+
- Node.js 18+
- Docker & Docker Compose
- Git

## Steps

### 1. Clone the Repository

```bash
git clone https://github.com/codingChickFox/travel-programme.git
cd travel-programme
```

### 2. Start Infrastructure

Start PostgreSQL and Keycloak with Docker:

```bash
docker compose up -d
```

Wait about 30 seconds for services to initialize.

### 3. Start Backend

Open a new terminal and run:

```bash
cd backend
mvn spring-boot:run
```

Or on Windows:
```bash
cd backend
mvnw.cmd spring-boot:run
```

Wait for the message: `Started TravelManagerApplication in X seconds`

Backend will be available at: http://localhost:8081/api

### 4. Start Frontend

Open another terminal and run:

```bash
cd frontend
npm install
npm start
```

Frontend will open automatically at: http://localhost:3000

## Quick Test

### Using the Web UI

1. Open http://localhost:3000
2. Click "Travel Groups" to create a new group
3. Create a travel with dates and destination
4. Add travelers with their personal information
5. Add expenses and categorize them

### Using the API

Test with curl:

```bash
# Get all travel groups
curl http://localhost:8081/api/travel-groups

# Create a travel group
curl -X POST http://localhost:8081/api/travel-groups \
  -H "Content-Type: application/json" \
  -d '{"name":"Friends Trip","description":"Group travels with friends"}'

# Create a travel
curl -X POST http://localhost:8081/api/travels \
  -H "Content-Type: application/json" \
  -d '{"name":"Barcelona 2025","destination":"Barcelona, Spain","startDate":"2025-08-01","endDate":"2025-08-10","travelGroupId":1}'
```

## Stopping the Application

Press `Ctrl+C` in each terminal running the backend and frontend.

Stop Docker services:

```bash
docker compose down
```

## Troubleshooting

### Backend won't start

- Check if port 8081 is already in use
- Ensure PostgreSQL is running: `docker compose ps`
- Check backend logs for database connection errors

### Frontend won't start

- Check if port 3000 is already in use
- Delete `node_modules` and run `npm install` again
- Clear npm cache: `npm cache clean --force`

### Docker services won't start

- Ensure Docker is running
- Check ports 5432 and 8080 are not in use
- Try: `docker compose down -v && docker compose up -d`

### API returns 403 Forbidden

This shouldn't happen in development mode. Check:
- SecurityConfig.java has `anyRequest().permitAll()`
- Backend was recompiled after any security changes

## Next Steps

- Read the [full README](../README.md) for detailed information
- Set up [Keycloak authentication](KEYCLOAK_SETUP.md)
- Explore the [API endpoints](API.md)
- Customize the application for your needs

## Support

For issues or questions:
- Check the documentation in ../README.md
- Review the [API endpoints documentation](API.md)
- Check Docker logs: `docker compose logs`
