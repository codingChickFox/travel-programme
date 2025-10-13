# Roles and Access Control

This document describes the role-based access control (RBAC) system implemented in the Travel Manager application.

## Overview

The Travel Manager application supports two user roles: **Admin** and **User**. Access control is enforced at the API level using JWT tokens from Keycloak. The role is extracted from the JWT token's `realm_access.roles` claim.

## User Roles

### Admin Role

**Identifier in JWT**: `admin` in `realm_access.roles`

**Permissions**:
- ✅ Can view all resources and all data
  - All travel groups, travels, travelers, and expenses
  - All personal data (email, phone, passport, ID card) for all travelers
- ✅ Can create all resources
  - Travel groups, travels, travelers, and expenses
- ✅ Can delete all resources
  - Can perform soft delete on any resource

**Use Cases**:
- System administrators
- Travel agency managers
- Superusers who need full access to all data

### User Role

**Identifier in JWT**: `user` in `realm_access.roles`

**Permissions**:
- ✅ Can view travels that they are included in (as a traveler)
  - Only travels where they are listed as a traveler
- ✅ Can view all travelers within their travels
  - Can see names of all travelers in the same travel
  - **CANNOT** see personal data (email, phone, date of birth, passport, ID card) of other travelers
  - **CAN** see their own complete personal data
- ✅ Can view their costs and group costs
  - Can see their own expense splits
  - Can see total group costs for travels they are in
  - Can see individual traveler costs within their group (aggregated amounts only)
- ✅ Can create resources
  - Can create their own travels, add travelers, and record expenses
- ❌ **CANNOT** delete resources
  - Deletion is restricted to admins only

**Use Cases**:
- Regular users planning trips
- Travelers managing their own travel information
- Users who should only see data for trips they are participating in

## JWT Token Structure

The application expects JWT tokens from Keycloak with the following claims:

```json
{
  "sub": "user-keycloak-id",
  "email": "user@example.com",
  "given_name": "John",
  "family_name": "Doe",
  "realm_access": {
    "roles": ["user"]  // or ["admin"]
  }
}
```

### Role Configuration in Keycloak

To configure roles in Keycloak:

1. Log in to Keycloak Admin Console
2. Select the `travel-manager` realm
3. Navigate to "Roles" > "Realm roles"
4. Create two roles:
   - `admin` - Full access role
   - `user` - Regular user role
5. Assign roles to users in "Users" > [Select User] > "Role mapping"

## Data Privacy Rules

### Personal Data Protection

The following fields are considered **personal data** and have restricted access:

- Email address
- Phone number
- Date of birth
- Passport number
- Passport expiry date
- ID card number
- ID card expiry date

**Access Rules**:
- **Admins**: Can view all personal data for all travelers
- **Users**: Can only view their own personal data
- **Users viewing other travelers**: Can only see first name and last name

### Data Transfer Objects (DTOs)

The application uses two DTOs for travelers:

1. **TravelerDTO** (Full data)
   - Contains all fields including personal data
   - Used for admins viewing any traveler
   - Used for users viewing their own traveler record

2. **TravelerPublicDTO** (Limited data)
   - Contains only: id, firstName, lastName, travelId
   - Used when users view other travelers in their group
   - Protects privacy by hiding sensitive information

## API Endpoints and Authorization

### Travel Groups

| Endpoint | Method | Admin | User |
|----------|--------|-------|------|
| `/api/travel-groups` | GET | All groups | Groups they're part of |
| `/api/travel-groups/{id}` | GET | Any group | Only if they're in a travel in that group |
| `/api/travel-groups` | POST | ✅ | ✅ |
| `/api/travel-groups/{id}` | PUT | ✅ | ✅ (own groups only) |
| `/api/travel-groups/{id}` | DELETE | ✅ | ❌ |

### Travels

| Endpoint | Method | Admin | User |
|----------|--------|-------|------|
| `/api/travels` | GET | All travels | Only their travels |
| `/api/travels/{id}` | GET | Any travel | Only if they're a traveler |
| `/api/travels` | POST | ✅ | ✅ |
| `/api/travels/{id}` | PUT | ✅ | ✅ (if they're in it) |
| `/api/travels/{id}` | DELETE | ✅ | ❌ |

### Travelers

| Endpoint | Method | Admin | User |
|----------|--------|-------|------|
| `/api/travelers` | GET | All travelers (full data) | Travelers in their travels (limited data for others) |
| `/api/travelers/{id}` | GET | Any traveler (full data) | Full data for self, limited for others |
| `/api/travelers` | POST | ✅ | ✅ |
| `/api/travelers/{id}` | PUT | ✅ | ✅ (own record only) |
| `/api/travelers/{id}` | DELETE | ✅ | ❌ |

### Expenses

| Endpoint | Method | Admin | User |
|----------|--------|-------|------|
| `/api/expenses` | GET | All expenses | Expenses for their travels |
| `/api/expenses/{id}` | GET | Any expense | Only if in that travel |
| `/api/expenses` | POST | ✅ | ✅ (for their travels) |
| `/api/expenses/{id}` | PUT | ✅ | ✅ (for their travels) |
| `/api/expenses/{id}` | DELETE | ✅ | ❌ |

### Expense Splits

| Endpoint | Method | Admin | User |
|----------|--------|-------|------|
| `/api/expenses/splits` | GET | All splits | Splits for their travels |
| `/api/expenses/{id}/splits` | GET | Any expense's splits | Only if in that travel |
| `/api/expenses/splits/traveler/{id}` | GET | Any traveler's splits | Own splits or splits in their travels |
| `/api/expenses/splits` | POST | ✅ | ✅ (for their travels) |

## Implementation Details

### Security Configuration

The security configuration is located in `SecurityConfig.java`:

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(authz -> authz
                .anyRequest().authenticated()
            )
            .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> {}));
        
        return http.build();
    }
}
```

### JWT Utility

The `JwtUtil` class provides methods to extract information from JWT tokens:
- `getCurrentKeycloakId()` - Get user's Keycloak ID
- `getCurrentUserEmail()` - Get user's email
- `isAdmin()` - Check if user has admin role
- `isUser()` - Check if user has user role
- `getCurrentUserRoles()` - Get all user roles

### Authorization Service

The `AuthorizationService` class provides authorization check methods:
- `canViewTravel(Travel)` - Check if user can view a travel
- `canViewTraveler(Traveler)` - Check if user can view a traveler
- `canViewPersonalData(Traveler)` - Check if user can view personal data
- `canViewExpense(Expense)` - Check if user can view an expense
- `canCreate()` - Check if user can create resources
- `canDelete()` - Check if user can delete resources

### User Synchronization

Users are automatically synchronized from Keycloak to the local database:
- When a user first authenticates, their information is stored in the `users` table
- The `UserService.getOrCreateCurrentUser()` method handles this synchronization
- User roles are extracted from the JWT token and stored in the database

## Testing

### Unit Tests

Role-based access control is tested with:
- Mock JWT tokens with different roles
- Authorization service tests with various user scenarios
- Controller tests with role-based access checks

### Integration Tests

End-to-end tests verify:
- Admin access to all resources
- User access limited to their own travels
- Personal data privacy for users viewing other travelers
- Proper error responses (403 Forbidden) for unauthorized access

## Security Considerations

1. **JWT Validation**: All JWT tokens are validated by Spring Security OAuth2 Resource Server
2. **Role Extraction**: Roles are extracted from the `realm_access.roles` claim
3. **Data Encryption**: Personal data is encrypted at rest using AES-256
4. **Transport Security**: Use HTTPS in production to protect JWT tokens in transit
5. **Token Expiration**: Configure appropriate token expiration times in Keycloak
6. **Audit Logging**: Consider adding audit logs for access to sensitive data

## Migration from Development Mode

The application currently runs in development mode with authentication disabled. To enable authentication:

1. **Update SecurityConfig.java**: Uncomment the OAuth2 configuration
2. **Configure Keycloak**: Set up the travel-manager realm with roles
3. **Update application.yml**: Ensure JWT issuer URI is correct
4. **Create Admin Users**: Assign admin role to administrators in Keycloak
5. **Create Regular Users**: Assign user role to regular users in Keycloak
6. **Test Authentication**: Verify JWT tokens are being validated
7. **Test Authorization**: Verify role-based access control is working

## Example Scenarios

### Scenario 1: Admin Views All Data

Admin logs in → Receives JWT with `admin` role → Can access:
- All travel groups
- All travels
- All travelers with full personal data
- All expenses and splits

### Scenario 2: User Plans a Trip

User logs in → Receives JWT with `user` role → Can:
1. Create a new travel
2. Add themselves as a traveler with full personal data
3. Invite friends by adding them as travelers (sees only their names)
4. Add expenses and split costs
5. View total group costs and individual splits

### Scenario 3: User Views Other Travelers

User views travelers in their travel → Sees:
- Their own complete information (email, phone, passport, etc.)
- Other travelers' names only (no personal data)
- Cannot view personal data of other travelers

### Scenario 4: User Attempts Deletion

User tries to delete a travel → Receives 403 Forbidden
- Only admins can delete resources
- Users can create and view but cannot delete

## Troubleshooting

### User Cannot Access Their Own Travels

**Possible Causes**:
1. User is not linked to a traveler record in that travel
2. User role is not properly set in Keycloak
3. JWT token is missing or invalid

**Solution**: Ensure the traveler record has the `user_id` field set to the user's ID

### Admin Cannot Access Resources

**Possible Causes**:
1. Admin role not assigned in Keycloak
2. JWT token doesn't include `realm_access.roles` claim
3. Role name mismatch (should be exactly "admin")

**Solution**: Verify the admin role is assigned in Keycloak and check the JWT token claims

### Personal Data Visible to Non-Owners

**Possible Causes**:
1. Authorization checks not implemented in the service layer
2. Wrong DTO being returned (TravelerDTO instead of TravelerPublicDTO)

**Solution**: Review the service layer and ensure proper DTO selection based on authorization

## References

- [Spring Security OAuth2 Resource Server](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/index.html)
- [Keycloak Documentation](https://www.keycloak.org/documentation)
- [JWT Introduction](https://jwt.io/introduction)
- [OWASP Access Control Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Access_Control_Cheat_Sheet.html)
