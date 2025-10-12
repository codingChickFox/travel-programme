# Security Considerations

This document outlines the security architecture and considerations for the Travel Manager application.

## Security Architecture

### Personal Data Encryption (At Rest)

**Status**: ✅ Implemented

The application encrypts sensitive personal data before storing it in the database:

#### Encrypted Fields
- Email addresses
- Phone numbers
- Passport numbers
- ID card numbers

#### Implementation Details
- **Algorithm**: AES-256 with HMAC-SHA512 (PBEWithHMACSHA512AndAES_256)
- **Library**: Jasypt (Java Simplified Encryption)
- **Method**: JPA AttributeConverters for transparent encryption/decryption
- **Key Storage**: Environment variable (`ENCRYPTION_SECRET_KEY`)
- **Salt/IV**: Random salt and IV for each encryption (prevents pattern detection)

#### How It Works
1. When data is saved to the database, JPA AttributeConverter encrypts it automatically
2. Encrypted data is stored as base64 strings in the database
3. When data is retrieved, AttributeConverter decrypts it transparently
4. Application and frontend receive decrypted data (protected by HTTPS in production)

#### Key Management
- Encryption key stored in environment variable (not in code)
- Key must be backed up securely - lost key means unrecoverable data
- Use a secrets management service in production (AWS Secrets Manager, Azure Key Vault)
- Rotate key according to your security policy (requires re-encryption of all data)

#### Migration from Unencrypted Data
If you have existing unencrypted data:
1. Apply database migration to increase column sizes (already included)
2. Existing plain text data will fail decryption on first access
3. Implement a data migration strategy to re-encrypt existing records
4. Consider running a one-time script to encrypt all existing data

### Current Configuration (Development Mode)

The application is configured for **development use** with the following security settings:

1. **CSRF Protection: DISABLED**
   - **Why**: This is a stateless REST API using JWT tokens (when OAuth2 is enabled)
   - **Rationale**: CSRF protection is not needed for stateless APIs because:
     - No session cookies are used
     - JWT tokens are sent in the Authorization header (not automatically by browsers)
     - Each request must explicitly include the token
   - **Note**: CSRF is only a concern when using cookie-based authentication

2. **Authentication: ENABLED**
   - JWT-based authentication through Keycloak
   - OAuth2 Resource Server configuration
   - For development without Keycloak, authentication can be disabled (see comments in SecurityConfig.java)

3. **Role-Based Access Control: ENABLED**
   - Two roles: Admin and User
   - Fine-grained permissions for viewing, creating, and deleting resources
   - Personal data privacy protection for non-owners
   - **See [ROLES_AND_ACCESS.md](ROLES_AND_ACCESS.md) for complete documentation**

4. **CORS: ENABLED**
   - Allows requests from localhost:3000 (frontend) and localhost:8080 (Keycloak)
   - Should be restricted to specific domains in production

## Production Security Checklist

Before deploying to production, complete the following:

### 1. Configure Keycloak Roles

Set up the required roles in Keycloak:

1. Create `admin` and `user` realm roles
2. Assign roles to users as needed
3. Ensure roles are included in JWT tokens via `realm_access.roles` claim

See [ROLES_AND_ACCESS.md](ROLES_AND_ACCESS.md) for detailed role configuration.

### 2. Verify Authentication is Enabled

Authentication is now enabled by default in `SecurityConfig.java`:

```java
@Bean
public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    http
        .cors(cors -> cors.configurationSource(corsConfigurationSource()))
        .csrf(csrf -> csrf.disable()) // Still disabled for stateless JWT API
        .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(authz -> authz
            .requestMatchers("/api/actuator/**").permitAll() // Health checks
            .anyRequest().authenticated()
        )
        .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> {}));
    
    return http.build();
}
```

### 3. Configure Keycloak for Production

- [ ] Use HTTPS for Keycloak
- [ ] Change default admin password
- [ ] Configure realm-specific settings
- [ ] Set up proper redirect URIs
- [ ] Enable 2FA for admin accounts
- [ ] Configure token expiration times
- [ ] Set up email verification

See [KEYCLOAK_SETUP.md](KEYCLOAK_SETUP.md) for detailed instructions.

### 4. Database Security

- [ ] Use strong database passwords
- [ ] Enable SSL/TLS for database connections
- [ ] Restrict database access to application servers only
- [ ] Regular backups with encryption
- [ ] Use environment variables for credentials (never hardcode)
- [ ] Set encryption key for personal data encryption

Update `application.yml`:
```yaml
spring:
  datasource:
    url: ${DB_URL}
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}

encryption:
  secret:
    key: ${ENCRYPTION_SECRET_KEY}
```

**Important**: The `ENCRYPTION_SECRET_KEY` environment variable must be set to a strong, random key. 
Once set, do not change this key as existing encrypted data will become unreadable. 
Use a key management service (AWS KMS, Azure Key Vault) for production.

### 5. API Security

- [ ] Enable HTTPS only (disable HTTP)
- [ ] Implement rate limiting
- [ ] Add input validation
- [ ] Sanitize output data
- [ ] Log security events
- [ ] Implement proper error handling (don't expose stack traces)

### 6. CORS Configuration

Update CORS to allow only production domains:

```java
@Bean
public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration configuration = new CorsConfiguration();
    configuration.setAllowedOrigins(Arrays.asList(
        "https://yourdomain.com",
        "https://keycloak.yourdomain.com"
    ));
    configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE"));
    configuration.setAllowedHeaders(Arrays.asList("*"));
    configuration.setAllowCredentials(true);
    
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", configuration);
    return source;
}
```

### 7. Secrets Management

Never commit secrets to version control:

- [ ] Use environment variables for all sensitive data
- [ ] Use a secrets manager (AWS Secrets Manager, Azure Key Vault, etc.)
- [ ] Rotate secrets regularly
- [ ] Use different credentials for each environment

### 8. Frontend Security

- [ ] Implement Content Security Policy (CSP)
- [ ] Use HTTPS only
- [ ] Sanitize user input
- [ ] Don't store tokens in localStorage (use memory or httpOnly cookies)
- [ ] Implement token refresh logic
- [ ] Add logout functionality

### 9. Monitoring and Logging

- [ ] Enable security audit logging
- [ ] Monitor for suspicious activity
- [ ] Set up alerts for failed authentication attempts
- [ ] Log all API access
- [ ] Regular security reviews

## Common Vulnerabilities Addressed

### ✅ SQL Injection
- **Protection**: Using JPA with parameterized queries
- **Status**: Protected by default

### ✅ Cross-Site Scripting (XSS)
- **Protection**: React escapes output by default
- **Backend**: JSON serialization prevents injection
- **Status**: Protected

### ✅ Cross-Site Request Forgery (CSRF)
- **Protection**: Not applicable for stateless JWT APIs
- **Note**: Disabled by design, not a vulnerability
- **Status**: N/A for REST API with JWT

### ⚠️ Broken Authentication
- **Status**: Currently disabled in development
- **Action Required**: Enable OAuth2/Keycloak for production

### ✅ Sensitive Data Exposure - Personal Data Encryption
- **Protection**: Personal data (email, phone, passport, ID card) encrypted at rest using AES-256
- **Implementation**: JPA AttributeConverters with Jasypt encryption library
- **Status**: Protected - data encrypted before storage in database
- **Note**: Encryption key must be set via environment variable in production

### ⚠️ Sensitive Data Exposure - Transport Security
- **Status**: Data transmitted over HTTP in development
- **Action Required**: Enable HTTPS for production

### ✅ Security Misconfiguration
- **Protection**: Default secure headers enabled by Spring Security
- **Status**: Basic protection in place

### ✅ Injection Attacks
- **Protection**: Input validation and parameterized queries
- **Status**: Protected

## Security Testing

### Automated Security Scanning

The project uses CodeQL for security analysis:

```bash
# Run security analysis
codeql database create codeql-db --language=java,javascript
codeql database analyze codeql-db --format=sarif-latest --output=results.sarif
```

### Manual Security Testing

Before production deployment:

1. **Penetration Testing**: Hire security professionals
2. **Vulnerability Scanning**: Use OWASP ZAP or similar tools
3. **Code Review**: Security-focused code review
4. **Dependency Scanning**: Check for vulnerable dependencies

```bash
# Check for vulnerable dependencies
cd backend
mvn dependency-check:check

cd ../frontend
npm audit
```

## Compliance

Depending on your use case, consider:

- **GDPR**: For EU users, implement data privacy controls
- **CCPA**: For California users
- **HIPAA**: If storing health information
- **PCI DSS**: If storing payment card information

## Reporting Security Issues

If you discover a security vulnerability:

1. **DO NOT** open a public issue
2. Email security concerns to: [your-email@example.com]
3. Include steps to reproduce
4. Allow time for patch before public disclosure

## Resources

- [OWASP Top 10](https://owasp.org/www-project-top-ten/)
- [Spring Security Documentation](https://docs.spring.io/spring-security/reference/)
- [Keycloak Security](https://www.keycloak.org/docs/latest/server_admin/#threat-model-mitigation)
- [React Security Best Practices](https://react.dev/learn/security)

## Updates

This security documentation should be reviewed and updated:
- Before each production deployment
- After any security-related code changes
- At least quarterly
- After any security incident
