# CI/CD Pipeline Documentation

## Overview

This document describes the GitHub Actions CI/CD pipelines for the Travel Manager application:

1. **PR Validation Pipeline** - Validates pull requests by building and testing code
2. **Build Pipeline** - Creates Docker images when code is merged to main

## Pipelines

### PR Validation Pipeline

**File**: `.github/workflows/pr-validation.yml`

This pipeline validates pull requests and pushes to the main branch by building and testing both the backend and frontend applications.

### Build Pipeline

**File**: `.github/workflows/build-docker-images.yml`

This pipeline builds Docker images for deployment. See [BUILD_PIPELINE.md](BUILD_PIPELINE.md) for detailed documentation.

## Trigger Events

The pipeline runs automatically on:
- Pull requests targeting the `main` branch
- Direct pushes to the `main` branch

## Jobs

The pipeline consists of two parallel jobs:

### 1. Backend Build and Test

**Job Name**: `backend-build-test`

**Environment**: Ubuntu Latest

**Steps**:
1. **Checkout code** - Uses `actions/checkout@v4` to clone the repository
2. **Set up JDK 17** - Uses `actions/setup-java@v4` with Temurin distribution and Maven caching
3. **Build backend** - Runs `mvn clean compile` to compile the Java application
4. **Run backend tests** - Runs `mvn test` to execute all backend tests

**Technologies**:
- Java 17
- Maven
- Spring Boot 3.5.6

**Test Coverage**:
- 61 tests covering unit, integration, and E2E scenarios
- Includes tests for services, controllers, converters, security, and encryption

### 2. Frontend Build and Test

**Job Name**: `frontend-build-test`

**Environment**: Ubuntu Latest

**Steps**:
1. **Checkout code** - Uses `actions/checkout@v4` to clone the repository
2. **Set up Node.js** - Uses `actions/setup-node@v4` with Node.js 18 and npm caching
3. **Install frontend dependencies** - Runs `npm install --legacy-peer-deps --ignore-scripts`
   - Uses `--legacy-peer-deps` to handle peer dependency conflicts
   - Uses `--ignore-scripts` to skip Cypress binary download (not needed for build/test)
4. **Build frontend** - Runs `CI=false npm run build` to create production build
   - Sets `CI=false` to treat linting warnings as warnings (not errors)
5. **Run frontend tests** - Runs `npm test -- --watchAll=false --passWithNoTests`

**Technologies**:
- Node.js 18
- npm
- React 18
- Jest (via react-scripts)

**Test Coverage**:
- 10 tests for formatting utilities
- Tests cover currency, date, time, and number formatting

## Pipeline Features

### Caching
- **Maven dependencies** are cached to speed up backend builds
- **npm dependencies** are cached to speed up frontend builds

### Parallel Execution
- Backend and frontend jobs run in parallel for faster feedback

### Modern Actions
- Uses latest versions of GitHub Actions (`@v4`)
- Compatible with the latest GitHub Actions runner features

## Configuration Decisions

### Backend Configuration
- Uses system Maven instead of Maven wrapper (mvnw) for simplicity
- Separates compile and test steps for better visibility of build vs test failures
- Uses Temurin JDK distribution (Eclipse Adoptium) - reliable and well-maintained

### Frontend Configuration
- Uses `--ignore-scripts` to avoid Cypress binary download issues in CI
- Sets `CI=false` to allow linting warnings without failing the build
- Uses `--legacy-peer-deps` to handle React 18 peer dependency warnings
- Uses `--passWithNoTests` to allow the pipeline to succeed even if no tests are found

## Local Testing

### Backend
```bash
cd backend
mvn clean compile  # Build
mvn test          # Test
```

### Frontend
```bash
cd frontend
npm install --legacy-peer-deps --ignore-scripts  # Install
CI=false npm run build                            # Build
npm test -- --watchAll=false                      # Test
```

## Success Criteria

The pipeline succeeds when:
- Backend compiles successfully
- All 61 backend tests pass
- Frontend builds successfully
- All 10 frontend tests pass

## Failure Handling

If any step fails:
- The job stops immediately
- The workflow is marked as failed
- GitHub sends notifications to PR authors and reviewers
- The PR cannot be merged until all checks pass (if branch protection is enabled)

## Future Enhancements

Potential improvements for the pipeline:

### Testing Enhancements
- [ ] Add Cypress E2E tests execution (requires backend to be running)
- [ ] Add code coverage reporting (JaCoCo for backend, Jest coverage for frontend)
- [ ] Add mutation testing

### Quality Gates
- [ ] Add SonarQube or CodeQL analysis
- [ ] Add dependency vulnerability scanning
- [ ] Add SAST/DAST security scanning

### Build Optimization
- [ ] Use build matrix for testing multiple Java/Node versions
- [x] Add Docker image building and publishing - See [BUILD_PIPELINE.md](BUILD_PIPELINE.md)
- [x] Add artifact uploading for build outputs - See [BUILD_PIPELINE.md](BUILD_PIPELINE.md)

### Deployment
- [ ] Add deployment steps for staging environment
- [ ] Add deployment steps for production environment
- [ ] Add smoke tests after deployment

## Related Documentation

- [Build Pipeline Documentation](BUILD_PIPELINE.md) - Docker image building and deployment
- [Backend Test Documentation](../backend/TEST_DOCUMENTATION.md)
- [Frontend Cypress Testing](../frontend/CYPRESS_TESTING.md)
- [Quality and Security Implementation](QUALITY_SECURITY_IMPLEMENTATION.md)
- [Dependabot Configuration](../.github/dependabot.yml)

## Support

For issues with the CI/CD pipeline:
1. Check the workflow run logs in GitHub Actions tab
2. Verify local build and test work as expected
3. Review this documentation for configuration details
4. Check for recent changes in dependencies (via Dependabot PRs)
