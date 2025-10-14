# GitHub Secrets Setup Guide

This guide explains how to configure GitHub Secrets for secure configuration of your Docker images and deployments.

## What are GitHub Secrets?

GitHub Secrets are encrypted environment variables that you can use in GitHub Actions workflows. They are stored securely and never exposed in logs.

## Required Secrets for Deployment

### Backend Secrets

| Secret Name | Description | Example Value |
|-------------|-------------|---------------|
| `DB_HOST` | Database hostname | `your-db.example.com` |
| `DB_PORT` | Database port | `5432` |
| `DB_NAME` | Database name | `travelmanager` |
| `DB_USER` | Database username | `traveluser` |
| `DB_PASSWORD` | Database password | `secure-password-here` |
| `KEYCLOAK_URL` | Keycloak base URL | `https://keycloak.example.com` |
| `KEYCLOAK_REALM` | Keycloak realm name | `travel-manager` |
| `ENCRYPTION_SECRET_KEY` | AES-256 encryption key | Generate with `openssl rand -base64 32` |

### Frontend Secrets

| Secret Name | Description | Example Value |
|-------------|-------------|---------------|
| `API_URL` | Backend API URL | `https://api.example.com/api` |

## How to Add Secrets

### Via GitHub Web Interface

1. Navigate to your repository on GitHub
2. Click **Settings** tab
3. In the left sidebar, click **Secrets and variables** > **Actions**
4. Click **New repository secret**
5. Enter the secret name (e.g., `DB_PASSWORD`)
6. Enter the secret value
7. Click **Add secret**

### Using GitHub CLI

```bash
# Install GitHub CLI if not already installed
# https://cli.github.com/

# Authenticate
gh auth login

# Add a secret
gh secret set DB_PASSWORD -b "your-secure-password"

# Add secret from a file
gh secret set ENCRYPTION_SECRET_KEY < secret-key.txt

# Add secret interactively (you'll be prompted to enter the value)
gh secret set DB_USER
```

## Generating Secure Values

### Encryption Key

Generate a strong AES-256 encryption key:

```bash
openssl rand -base64 32
```

Save this value as the `ENCRYPTION_SECRET_KEY` secret.

⚠️ **Important**: Never change this key in production without re-encrypting all existing data!

### Database Password

Generate a strong database password:

```bash
openssl rand -base64 24
```

### Keycloak URLs

Format: `http://hostname:port` or `https://hostname`

Examples:
- Development: `http://localhost:8080`
- Production: `https://keycloak.yourdomain.com`

## Using Secrets in Workflows

### In docker-compose.prod.yml

Secrets are not directly accessible in docker-compose files. Instead, use them in deployment scripts or workflows:

```yaml
# In GitHub Actions workflow
- name: Deploy with Docker Compose
  env:
    SPRING_DATASOURCE_PASSWORD: ${{ secrets.DB_PASSWORD }}
    ENCRYPTION_SECRET_KEY: ${{ secrets.ENCRYPTION_SECRET_KEY }}
    REACT_APP_API_URL: ${{ secrets.API_URL }}
  run: |
    docker compose -f docker-compose.prod.yml up -d
```

### In Kubernetes

```yaml
apiVersion: v1
kind: Secret
metadata:
  name: travel-manager-secrets
type: Opaque
stringData:
  db-password: ${{ secrets.DB_PASSWORD }}
  encryption-key: ${{ secrets.ENCRYPTION_SECRET_KEY }}
```

## Environment-Specific Secrets

For multiple environments (dev, staging, production), use environment-specific secrets:

- `DEV_DB_PASSWORD`
- `STAGING_DB_PASSWORD`
- `PROD_DB_PASSWORD`

Then use GitHub Environments to manage which secrets are available in each workflow run.

## Secrets Best Practices

### ✅ DO

1. **Rotate secrets regularly** - Change passwords and keys periodically
2. **Use strong, random values** - Use password generators or `openssl rand`
3. **Limit access** - Only give access to team members who need it
4. **Use separate secrets per environment** - Don't reuse production secrets in development
5. **Back up encryption keys** - Store a secure backup of `ENCRYPTION_SECRET_KEY`
6. **Audit secret usage** - Review which workflows access which secrets

### ❌ DON'T

1. **Don't commit secrets** - Never put secrets in code or configuration files
2. **Don't echo secrets** - Never print secrets in logs (`echo $SECRET`)
3. **Don't share secrets** - Don't send secrets via chat, email, or shared documents
4. **Don't use weak values** - Don't use `password123` or simple patterns
5. **Don't hardcode defaults** - Don't set default secret values in code

## Verifying Secrets

After adding secrets, verify they're available:

1. Go to **Settings** > **Secrets and variables** > **Actions**
2. You should see your secrets listed (values are hidden)
3. Click on a secret to update it if needed

## Troubleshooting

### Secret Not Available in Workflow

**Problem**: Workflow fails with "secret not found"

**Solutions**:
- Verify secret name matches exactly (case-sensitive)
- Check if using repository secrets vs. environment secrets
- Ensure workflow has permission to access secrets

### Wrong Secret Value

**Problem**: Application fails to connect with "authentication failed"

**Solutions**:
- Update the secret value in GitHub
- Redeploy or restart the application
- Check if secret value has special characters that need escaping

### Encryption Key Issues

**Problem**: Application fails with "decryption error" after changing encryption key

**Solution**:
- ⚠️ **Never change encryption key without data migration**
- See [docs/ENCRYPTION.md](ENCRYPTION.md) for key rotation procedures
- Restore the old key or perform data re-encryption

## Security Notes

- Secrets are encrypted at rest in GitHub
- Secret values are redacted in logs
- Only collaborators with admin or write access can manage secrets
- Workflows from forked repositories cannot access secrets (security feature)
- Enable two-factor authentication (2FA) for all accounts with secret access

## Additional Resources

- [GitHub Docs: Encrypted Secrets](https://docs.github.com/en/actions/security-guides/encrypted-secrets)
- [GitHub CLI Secret Commands](https://cli.github.com/manual/gh_secret)
- [Encryption Documentation](ENCRYPTION.md)
- [Build Pipeline Documentation](BUILD_PIPELINE.md)

## Support

For questions about secrets configuration:
1. Review this documentation
2. Check the [Build Pipeline docs](BUILD_PIPELINE.md)
3. Verify secret names and values
4. Check GitHub Actions workflow logs
5. Review [Encryption documentation](ENCRYPTION.md) for encryption key issues
