# Keycloak Setup Guide

This guide will help you configure Keycloak for the Travel Manager application.

## Starting Keycloak

Keycloak is included in the Docker Compose configuration and will start automatically:

```bash
docker-compose up -d
```

Access Keycloak at: http://localhost:8080

**Default Admin Credentials:**
- Username: `admin`
- Password: `admin`

## Initial Configuration

### 1. Create a Realm

1. Log in to Keycloak Admin Console
2. Click on the dropdown in the top-left (currently showing "master")
3. Click "Create Realm"
4. Enter realm name: `travel-manager`
5. Click "Create"

### 2. Create a Client for the Backend API

1. In the `travel-manager` realm, go to "Clients"
2. Click "Create Client"
3. Configure:
   - **Client ID**: `travel-manager-backend`
   - **Client Protocol**: `openid-connect`
4. Click "Next"
5. Configure capabilities:
   - **Client authentication**: OFF
   - **Authorization**: OFF
   - **Standard flow**: ON
   - **Direct access grants**: ON
6. Click "Next"
7. Configure access settings:
   - **Valid redirect URIs**: `http://localhost:8081/*`
   - **Web origins**: `http://localhost:8081`
8. Click "Save"

### 3. Create a Client for the Frontend

1. Go to "Clients" and click "Create Client"
2. Configure:
   - **Client ID**: `travel-manager-frontend`
   - **Client Protocol**: `openid-connect`
3. Click "Next"
4. Configure capabilities:
   - **Client authentication**: OFF
   - **Authorization**: OFF
   - **Standard flow**: ON
   - **Direct access grants**: OFF
5. Click "Next"
6. Configure access settings:
   - **Valid redirect URIs**: `http://localhost:3000/*`
   - **Web origins**: `http://localhost:3000`
7. Click "Save"

### 4. Create Test Users

1. Go to "Users"
2. Click "Create new user"
3. Fill in:
   - **Username**: `testuser`
   - **Email**: `testuser@example.com`
   - **First name**: `Test`
   - **Last name**: `User`
   - **Email verified**: ON
4. Click "Create"
5. Go to the "Credentials" tab
6. Click "Set password"
7. Enter password: `password` (or your choice)
8. Set "Temporary" to OFF
9. Click "Save"

### 5. Configure Google Identity Provider (Optional)

To enable "Sign in with Google":

1. Create Google OAuth2 credentials:
   - Go to [Google Cloud Console](https://console.cloud.google.com/)
   - Create a new project or select existing
   - Go to "APIs & Services" > "Credentials"
   - Click "Create Credentials" > "OAuth 2.0 Client ID"
   - Application type: Web application
   - Add authorized redirect URI: `http://localhost:8080/realms/travel-manager/broker/google/endpoint`
   - Save and note the Client ID and Client Secret

2. In Keycloak:
   - Go to "Identity Providers"
   - Click on "Google"
   - Fill in:
     - **Client ID**: (from Google Cloud Console)
     - **Client Secret**: (from Google Cloud Console)
   - Click "Save"

## Enabling Authentication in the Application

### Backend Configuration

By default, the backend is configured to allow all requests for development. To enable OAuth2 authentication:

1. Edit `backend/src/main/java/com/travelmanager/config/SecurityConfig.java`
2. Replace the `filterChain` method:

```java
@Bean
public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    http
        .cors(cors -> cors.configurationSource(corsConfigurationSource()))
        .csrf(csrf -> csrf.disable())
        .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(authz -> authz
            .requestMatchers("/api/**").authenticated()
            .anyRequest().authenticated()
        )
        .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> {}));
    
    return http.build();
}
```

3. Verify `application.yml` has correct Keycloak URLs:

```yaml
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: http://localhost:8080/realms/travel-manager
          jwk-set-uri: http://localhost:8080/realms/travel-manager/protocol/openid-connect/certs
```

### Frontend Configuration

To integrate Keycloak authentication in the React frontend:

1. Install the Keycloak JavaScript adapter:
```bash
cd frontend
npm install keycloak-js
```

2. Create a Keycloak configuration file `frontend/src/keycloak.js`:

```javascript
import Keycloak from 'keycloak-js';

const keycloak = new Keycloak({
  url: 'http://localhost:8080',
  realm: 'travel-manager',
  clientId: 'travel-manager-frontend'
});

export default keycloak;
```

3. Update `frontend/src/index.js` to initialize Keycloak:

```javascript
import React from 'react';
import ReactDOM from 'react-dom/client';
import './index.css';
import App from './App';
import keycloak from './keycloak';

const root = ReactDOM.createRoot(document.getElementById('root'));

keycloak.init({ onLoad: 'login-required' }).then((authenticated) => {
  if (authenticated) {
    root.render(
      <React.StrictMode>
        <App />
      </React.StrictMode>
    );
  } else {
    window.location.reload();
  }
});
```

4. Update API calls to include the authentication token in `frontend/src/services/api.js`:

```javascript
import axios from 'axios';
import keycloak from '../keycloak';

const API_BASE_URL = 'http://localhost:8081/api';

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Add a request interceptor to include the token
api.interceptors.request.use(
  (config) => {
    if (keycloak.token) {
      config.headers.Authorization = `Bearer ${keycloak.token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// Add response interceptor to handle token refresh
api.interceptors.response.use(
  (response) => response,
  async (error) => {
    if (error.response?.status === 401) {
      try {
        await keycloak.updateToken(5);
        error.config.headers.Authorization = `Bearer ${keycloak.token}`;
        return axios(error.config);
      } catch (refreshError) {
        keycloak.logout();
      }
    }
    return Promise.reject(error);
  }
);

// ... rest of the API methods
```

## Testing Authentication

1. Start all services:
```bash
# Terminal 1: Start Keycloak and PostgreSQL
docker-compose up

# Terminal 2: Start backend
cd backend
./mvnw spring-boot:run

# Terminal 3: Start frontend
cd frontend
npm start
```

2. Access the application at http://localhost:3000
3. You should be redirected to Keycloak login page
4. Log in with the test user credentials
5. You should be redirected back to the application

## Troubleshooting

### Issue: "Invalid redirect URI"
- Verify the redirect URIs in Keycloak client configuration match exactly
- Include the wildcard: `http://localhost:3000/*`

### Issue: "CORS errors"
- Verify Web Origins are set correctly in Keycloak client
- Check backend CORS configuration in SecurityConfig.java

### Issue: "Token validation failed"
- Verify the issuer-uri in application.yml matches the Keycloak realm
- Check that Keycloak is accessible at http://localhost:8080

### Issue: "Unable to connect to Keycloak"
- Ensure Docker containers are running: `docker-compose ps`
- Check Keycloak logs: `docker-compose logs keycloak`
- Wait for Keycloak to fully start (can take 30-60 seconds)

## Production Considerations

For production deployment:

1. **Use HTTPS**: Configure SSL/TLS for Keycloak
2. **Change admin password**: Use strong passwords for admin accounts
3. **Configure proper realm**: Create production-specific realm
4. **Set up email**: Configure SMTP for password reset and verification
5. **Enable 2FA**: Configure two-factor authentication
6. **Regular backups**: Backup Keycloak database
7. **Update issuer URIs**: Use production domain names
8. **Secure secrets**: Use environment variables for sensitive data

## Additional Resources

- [Keycloak Documentation](https://www.keycloak.org/documentation)
- [Keycloak JavaScript Adapter](https://www.keycloak.org/docs/latest/securing_apps/#_javascript_adapter)
- [Spring Security OAuth2 Resource Server](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/index.html)
