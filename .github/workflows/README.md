# GitHub Actions Workflows

This directory contains the CI/CD workflows for the Travel Manager application.

## Workflows

### 1. PR Validation (`pr-validation.yml`)

**Triggers:**
- Pull requests targeting `main` branch
- Direct pushes to `main` branch

**Purpose:** Validates code quality by building and testing both backend and frontend.

**Jobs:**
- **backend-build-test**: Compiles Java code and runs 61 backend tests
- **frontend-build-test**: Builds React app and runs 10 frontend tests

**Documentation:** See [docs/CI_CD_PIPELINE.md](../../docs/CI_CD_PIPELINE.md)

### 2. Build Docker Images (`build-docker-images.yml`)

**Triggers:**
- Pushes to `main` branch (typically from merged PRs)

**Purpose:** Builds production-ready Docker images for deployment.

**Jobs:**
- **build-backend**: Creates backend Docker image with configurable settings
- **build-frontend**: Creates frontend Docker image with runtime configuration
- **build-summary**: Generates deployment information and artifact details

**Artifacts:**
- `backend-docker-image` (backend-image.tar.gz) - 7 day retention
- `frontend-docker-image` (frontend-image.tar.gz) - 7 day retention

**Documentation:** See [docs/BUILD_PIPELINE.md](../../docs/BUILD_PIPELINE.md)

## Configuration

Both workflows use:
- Latest GitHub Actions (`@v4`)
- Dependency caching for faster builds
- Parallel execution where possible

### Environment Variables

#### Backend Configuration
Set these via GitHub Secrets for secure values:
- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `SPRING_SECURITY_OAUTH2_RESOURCESERVER_JWT_ISSUER_URI`
- `SPRING_SECURITY_OAUTH2_RESOURCESERVER_JWT_JWK_SET_URI`
- `ENCRYPTION_SECRET_KEY`

#### Frontend Configuration
- `REACT_APP_API_URL` - Backend API URL

See `.env.example` files in backend and frontend directories for reference values.

**Setup Guide**: See [docs/GITHUB_SECRETS_SETUP.md](../../docs/GITHUB_SECRETS_SETUP.md) for detailed instructions on configuring GitHub Secrets.

## Adding Container Registry

To push images to a container registry (GitHub Container Registry, Docker Hub, AWS ECR, etc.):

1. Add registry credentials as GitHub Secrets
2. Update `build-docker-images.yml` with login and push steps
3. See [docs/BUILD_PIPELINE.md#container-registry-integration](../../docs/BUILD_PIPELINE.md#container-registry-integration) for examples

## Workflow Management

### Disabling Workflows

To temporarily disable a workflow, edit the YAML file and change:
```yaml
on: push
```
to:
```yaml
on: workflow_dispatch  # Manual trigger only
```

### Manual Triggers

Add `workflow_dispatch` to enable manual workflow runs:
```yaml
on:
  push:
    branches: [ main ]
  workflow_dispatch:  # Enables "Run workflow" button in GitHub UI
```

## Troubleshooting

### Workflow Not Running

1. Check if workflows are enabled in repository settings
2. Verify the branch name matches the trigger (main vs master)
3. Check GitHub Actions usage limits
4. Review workflow run logs in the Actions tab

### Build Failures

1. Check individual job logs in GitHub Actions
2. Verify all required secrets are configured
3. Test builds locally using the same commands
4. Review recent dependency updates from Dependabot

## Related Documentation

- [CI/CD Pipeline Documentation](../../docs/CI_CD_PIPELINE.md)
- [Build Pipeline Documentation](../../docs/BUILD_PIPELINE.md)
- [Encryption Configuration](../../docs/ENCRYPTION.md)
- [Quick Start Guide](../../docs/QUICKSTART.md)
