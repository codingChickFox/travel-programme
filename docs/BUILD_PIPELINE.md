# Build Pipeline Documentation

## Overview

This document describes the automated build pipeline that creates Docker images for both the backend and frontend applications whenever code is merged into the main branch.

## Pipeline Location

**File**: `.github/workflows/build-docker-images.yml`

## Trigger Events

The pipeline runs automatically on:
- Pushes to the `main` branch (typically from merged pull requests)

## Pipeline Jobs

### 1. Build Backend Docker Image

**Job Name**: `build-backend`

**Steps**:
1. Checkout code
2. Set up Docker Buildx for advanced build features
3. Build backend Docker image with multi-stage build
4. Save the image as a compressed artifact
5. Upload artifact for download

**Output**: `travel-manager-backend:latest` Docker image

### 2. Build Frontend Docker Image

**Job Name**: `build-frontend`

**Steps**:
1. Checkout code
2. Set up Docker Buildx
3. Build frontend Docker image with multi-stage build
4. Save the image as a compressed artifact
5. Upload artifact for download

**Output**: `travel-manager-frontend:latest` Docker image

### 3. Build Summary

**Job Name**: `build-summary`

Generates a summary with:
- Built image names and tags
- Configuration requirements
- Usage instructions

## Docker Images

### Backend Image

**Base Image**: `eclipse-temurin:17-jre-alpine`

**Build Process**:
1. Uses Maven to compile and package the Spring Boot application
2. Creates a minimal runtime image with only the JAR file
3. Runs as non-root user for security

**Exposed Port**: 8081

**Configurable Environment Variables**:

| Variable | Description | Default |
|----------|-------------|---------|
| `SPRING_DATASOURCE_URL` | PostgreSQL database connection URL | `jdbc:postgresql://postgres:5432/travelmanager` |
| `SPRING_DATASOURCE_USERNAME` | Database username | `traveluser` |
| `SPRING_DATASOURCE_PASSWORD` | Database password | `travelpass` |
| `SPRING_SECURITY_OAUTH2_RESOURCESERVER_JWT_ISSUER_URI` | Keycloak issuer URI | `http://keycloak:8080/realms/travel-manager` |
| `SPRING_SECURITY_OAUTH2_RESOURCESERVER_JWT_JWK_SET_URI` | Keycloak JWK set URI | `http://keycloak:8080/realms/travel-manager/protocol/openid-connect/certs` |
| `ENCRYPTION_SECRET_KEY` | AES-256 encryption key for sensitive data | `defaultSecretKeyChangeInProduction` |
| `SERVER_PORT` | Server port | `8081` |

**Security Notes**:
- Always set a strong `ENCRYPTION_SECRET_KEY` in production (minimum 32 characters)
- Use secrets management (GitHub Secrets, AWS Secrets Manager, etc.) for sensitive values
- Generate key with: `openssl rand -base64 32`

### Frontend Image

**Base Image**: `nginx:1.25-alpine`

**Build Process**:
1. Uses Node.js to build the React application
2. Copies built files to nginx for serving
3. Configures runtime environment variable injection

**Exposed Port**: 80

**Configurable Environment Variables**:

| Variable | Description | Default |
|----------|-------------|---------|
| `REACT_APP_API_URL` | Backend API URL | `http://localhost:8081/api` |

**Features**:
- Runtime configuration (no rebuild needed for different environments)
- Nginx-based serving with proper caching headers
- Health check endpoint at `/health`
- Support for React Router with proper fallback

## Using the Docker Images

### Download from Artifacts

After the pipeline runs successfully:

1. Go to the GitHub Actions tab
2. Click on the latest "Build Docker Images" workflow run
3. Download the artifacts:
   - `backend-docker-image` (backend-image.tar.gz)
   - `frontend-docker-image` (frontend-image.tar.gz)

### Load Images

```bash
# Load backend image
docker load < backend-image.tar.gz

# Load frontend image
docker load < frontend-image.tar.gz
```

### Run with Docker Compose

A production-ready docker-compose configuration is available:

```bash
# Set environment variables (or use .env file)
export ENCRYPTION_SECRET_KEY="your-secure-key-here"
export POSTGRES_PASSWORD="secure-password"

# Start all services
docker compose -f docker-compose.prod.yml up -d
```

### Run Manually

#### Backend

```bash
docker run -d \
  --name travel-backend \
  -p 8081:8081 \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://your-db-host:5432/travelmanager \
  -e SPRING_DATASOURCE_USERNAME=your-db-user \
  -e SPRING_DATASOURCE_PASSWORD=your-db-password \
  -e ENCRYPTION_SECRET_KEY=your-encryption-key \
  travel-manager-backend:latest
```

#### Frontend

```bash
docker run -d \
  --name travel-frontend \
  -p 3000:80 \
  -e REACT_APP_API_URL=http://your-backend-host:8081/api \
  travel-manager-frontend:latest
```

## Container Registry Integration

Currently, images are not pushed to a container registry. To enable this:

### Using GitHub Container Registry (GHCR)

1. Create a GitHub Personal Access Token with `write:packages` permission
2. Add it as a repository secret named `GHCR_TOKEN`
3. Update `.github/workflows/build-docker-images.yml`:

```yaml
- name: Log in to GitHub Container Registry
  uses: docker/login-action@v3
  with:
    registry: ghcr.io
    username: ${{ github.actor }}
    password: ${{ secrets.GHCR_TOKEN }}

- name: Build and push backend Docker image
  uses: docker/build-push-action@v5
  with:
    context: ./backend
    push: true
    tags: |
      ghcr.io/${{ github.repository }}/backend:latest
      ghcr.io/${{ github.repository }}/backend:${{ github.sha }}
```

### Using Docker Hub

1. Create a Docker Hub access token
2. Add credentials as secrets: `DOCKERHUB_USERNAME` and `DOCKERHUB_TOKEN`
3. Update the workflow similarly to use Docker Hub registry

### Using AWS ECR, Azure ACR, or Google GCR

Refer to the respective cloud provider's documentation for authentication and pushing images.

## Configuration Best Practices

### Development Environment

Use default values or local configuration:

```env
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/travelmanager
REACT_APP_API_URL=http://localhost:8081/api
```

### Staging/Production Environment

Use secrets management:

**AWS Secrets Manager**:
```bash
export ENCRYPTION_SECRET_KEY=$(aws secretsmanager get-secret-value \
  --secret-id travel-manager/encryption-key \
  --query SecretString --output text)
```

**GitHub Secrets** (for deployments from Actions):
```yaml
env:
  ENCRYPTION_SECRET_KEY: ${{ secrets.ENCRYPTION_SECRET_KEY }}
  SPRING_DATASOURCE_PASSWORD: ${{ secrets.DB_PASSWORD }}
```

**Kubernetes Secrets**:
```yaml
env:
- name: ENCRYPTION_SECRET_KEY
  valueFrom:
    secretKeyRef:
      name: travel-manager-secrets
      key: encryption-key
```

## Pipeline Features

### Build Caching

- Uses GitHub Actions cache for faster builds
- Maven dependencies are cached in backend build
- npm dependencies are cached in frontend build
- Docker layer caching enabled

### Parallel Execution

- Backend and frontend builds run in parallel
- Reduces total build time

### Artifact Retention

- Images are stored as artifacts for 7 days
- Can be downloaded and used for testing or deployment

### Build Information

Each image is tagged with:
- `latest` - Always points to the most recent build
- `<commit-sha>` - Specific version for traceability

## Troubleshooting

### Build Fails

1. Check the GitHub Actions logs for specific error messages
2. Verify the Dockerfiles are correct
3. Test the build locally:
   ```bash
   docker build -t test-backend ./backend
   docker build -t test-frontend ./frontend
   ```

**Note**: Some Docker environments may experience npm installation issues due to network/security restrictions. The GitHub Actions environment is configured to handle these builds properly. If local builds fail with npm errors but the workflow succeeds, this is expected behavior.

### Image Too Large

Current image sizes:
- Backend: ~200-300 MB (JRE + JAR)
- Frontend: ~25-50 MB (nginx + static files)

To reduce size:
- Backend: Already using Alpine-based JRE
- Frontend: Already using Alpine-based nginx

### Runtime Configuration Issues

**Backend**:
- Check database connectivity
- Verify Keycloak URLs are accessible
- Ensure encryption key is set

**Frontend**:
- Check that env-config.js is generated
- Verify API URL is correct
- Check browser console for errors

## Monitoring and Health Checks

### Backend Health Check

```bash
curl http://localhost:8081/api/actuator/health
```

### Frontend Health Check

```bash
curl http://localhost/health
```

### Docker Compose Health Checks

The `docker-compose.prod.yml` includes health checks for all services:
- PostgreSQL: `pg_isready`
- Keycloak: HTTP health endpoint
- Backend: Spring Boot actuator health endpoint
- Frontend: nginx health endpoint

## Related Documentation

- [GitHub Secrets Setup Guide](GITHUB_SECRETS_SETUP.md) - Configure secrets for deployment
- [Dockerfile Best Practices](https://docs.docker.com/develop/develop-images/dockerfile_best-practices/)
- [GitHub Actions Documentation](https://docs.github.com/en/actions)
- [Docker Compose Documentation](https://docs.docker.com/compose/)
- [Encryption Configuration](ENCRYPTION.md)
- [CI/CD Pipeline](CI_CD_PIPELINE.md)

## Support

For issues with the build pipeline:
1. Check GitHub Actions workflow logs
2. Verify Dockerfile syntax
3. Test builds locally with Docker
4. Review environment variable configuration
5. Check this documentation for configuration details
