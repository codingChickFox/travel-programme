# Personal Data Encryption

This document describes the encryption implementation for sensitive personal data in the Travel Manager application.

## Overview

The application encrypts the following sensitive personal data before storing it in the database:

- **Email addresses**
- **Phone numbers**
- **Passport numbers**
- **ID card numbers**

## Encryption Details

### Algorithm
- **Encryption**: AES-256 (PBEWithHMACSHA512AndAES_256)
- **Key Derivation**: PBKDF2 with HMAC-SHA512
- **Iterations**: 1000 (for key derivation)
- **Salt**: Random salt generated for each encryption
- **IV**: Random initialization vector for each encryption

### Implementation
- **Library**: Jasypt (Java Simplified Encryption)
- **Method**: JPA AttributeConverters for transparent encryption/decryption
- **Automatic**: Encryption/decryption happens automatically when saving/loading entities

## Configuration

### Development

In development, a default encryption key is used. Set it in `application.yml`:

```yaml
encryption:
  secret:
    key: ${ENCRYPTION_SECRET_KEY:defaultSecretKeyChangeInProduction}
```

### Production

**⚠️ IMPORTANT**: In production, you **MUST** set a strong encryption key via environment variable:

```bash
export ENCRYPTION_SECRET_KEY="your-very-secure-random-key-here"
```

#### Generating a Secure Key

Use one of these methods to generate a secure encryption key:

```bash
# Using openssl (recommended)
openssl rand -base64 32

# Using /dev/urandom
head -c 32 /dev/urandom | base64

# Using pwgen
pwgen 32 1
```

Example:
```bash
export ENCRYPTION_SECRET_KEY="wX9vK2pL8mN4qR6sT1uV3wX5yZ7aB9cD0eF2gH4iJ6k="
```

### Docker Compose

Add the encryption key to your docker-compose.yml:

```yaml
services:
  backend:
    environment:
      - ENCRYPTION_SECRET_KEY=${ENCRYPTION_SECRET_KEY}
```

Then create a `.env` file (and add it to .gitignore):

```
ENCRYPTION_SECRET_KEY=wX9vK2pL8mN4qR6sT1uV3wX5yZ7aB9cD0eF2gH4iJ6k=
```

### Kubernetes

Use Kubernetes Secrets:

```yaml
apiVersion: v1
kind: Secret
metadata:
  name: travel-manager-secrets
type: Opaque
data:
  encryption-key: d1g5dksycEw4bU40cVI2c1QxdVYzd1g1eVo3YUI5Y0QwZUYyZ0g0aUo2az0=  # base64 encoded
---
apiVersion: apps/v1
kind: Deployment
metadata:
  name: travel-manager-backend
spec:
  template:
    spec:
      containers:
      - name: backend
        env:
        - name: ENCRYPTION_SECRET_KEY
          valueFrom:
            secretKeyRef:
              name: travel-manager-secrets
              key: encryption-key
```

### Cloud Secrets Management

For production deployments, use a secrets management service:

#### AWS Secrets Manager

```bash
# Store the secret
aws secretsmanager create-secret \
  --name travel-manager/encryption-key \
  --secret-string "your-encryption-key"

# In your application configuration
export ENCRYPTION_SECRET_KEY=$(aws secretsmanager get-secret-value \
  --secret-id travel-manager/encryption-key \
  --query SecretString \
  --output text)
```

#### Azure Key Vault

```bash
# Store the secret
az keyvault secret set \
  --vault-name your-keyvault \
  --name encryption-key \
  --value "your-encryption-key"

# In your application configuration
export ENCRYPTION_SECRET_KEY=$(az keyvault secret show \
  --vault-name your-keyvault \
  --name encryption-key \
  --query value \
  --output tsv)
```

## Key Management Best Practices

### ✅ DO

1. **Use a strong, random key**: At least 32 bytes of random data
2. **Store key securely**: Use environment variables or secrets management service
3. **Backup the key**: Lost key = unrecoverable data
4. **Restrict access**: Only authorized personnel should have access to the key
5. **Use different keys per environment**: Dev, staging, and production should have different keys
6. **Audit key access**: Log who accesses the encryption key

### ❌ DON'T

1. **Don't commit keys to version control**: Never include keys in git
2. **Don't share keys**: Each environment should have its own key
3. **Don't hardcode keys**: Always use environment variables or secrets managers
4. **Don't use weak keys**: Short or predictable keys are insecure
5. **Don't change the key without re-encryption**: Existing data will become unreadable

## Data Migration

### Migrating Existing Data

If you have existing unencrypted data in the database:

1. **Backup your database** before proceeding
2. Apply the database migration (column sizes increased automatically)
3. Run a data migration script to re-encrypt existing records:

```java
// Example migration script (pseudocode)
List<Traveler> travelers = travelerRepository.findAll();
for (Traveler traveler : travelers) {
    // Simply re-saving will trigger encryption
    travelerRepository.save(traveler);
}
```

### Key Rotation

If you need to rotate the encryption key:

1. **Backup your database**
2. Deploy code with dual-key support (reads old key, writes new key)
3. Run migration script to re-encrypt all data with new key
4. Remove old key after migration completes

## Troubleshooting

### "Failed to decrypt data" error

**Cause**: Encryption key has changed or is incorrect

**Solution**: 
- Verify `ENCRYPTION_SECRET_KEY` environment variable is set correctly
- Check that the key hasn't changed since data was encrypted
- Restore from backup if key is lost (data is unrecoverable without the key)

### Poor Performance

**Cause**: Encryption/decryption overhead on large datasets

**Solutions**:
- Increase pool size in `EncryptionConfig.java`
- Consider caching frequently accessed data
- Use pagination for large result sets

### Database Column Too Small

**Cause**: Encrypted data is larger than plain text

**Solution**: 
- Migration script already increases column sizes to 512 characters
- If still insufficient, increase further in database migration

## Testing

The encryption implementation includes comprehensive tests:

### Unit Tests
- `EncryptedStringConverterTest`: Tests encryption/decryption logic
- Verifies null handling, empty strings, and special characters
- Confirms random salt/IV produces different encrypted values

### Integration Tests
- `TravelerEncryptionIntegrationTest`: Tests end-to-end encryption
- Verifies data is encrypted in database
- Confirms proper decryption when reading data
- Tests multiple records with same plaintext encrypt differently

Run tests:
```bash
cd backend
mvn test
```

## Security Considerations

### At Rest
✅ **Protected**: Data is encrypted in the database using AES-256

### In Transit
⚠️ **Development**: HTTP is used (data is unencrypted in transit)
✅ **Production**: HTTPS must be enabled (encrypts data in transit)

### In Memory
⚠️ **Limitation**: Data is decrypted in application memory
- Mitigated by: Proper server security, memory encryption (if available), secure garbage collection

### Key Security
✅ **Protected**: Key stored in environment variables, not in code
✅ **Best Practice**: Use secrets management service in production

## Compliance

This implementation helps meet compliance requirements:

- **GDPR**: Encryption at rest for EU personal data
- **HIPAA**: Encryption of protected health information (if applicable)
- **PCI DSS**: Encryption of cardholder data (if storing payment info)
- **CCPA**: Protection of California resident data

## Further Reading

- [Jasypt Documentation](http://www.jasypt.org/)
- [OWASP Cryptographic Storage Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Cryptographic_Storage_Cheat_Sheet.html)
- [NIST Encryption Guidelines](https://csrc.nist.gov/projects/cryptographic-standards-and-guidelines)
