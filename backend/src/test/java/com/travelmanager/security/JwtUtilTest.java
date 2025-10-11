package com.travelmanager.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Unit tests for JwtUtil.
 */
class JwtUtilTest {

    private JwtUtil jwtUtil;
    private Jwt mockJwt;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        SecurityContextHolder.clearContext();
    }

    @Test
    void getCurrentKeycloakIdReturnsSubject() {
        mockJwt = createMockJwt("test-keycloak-id", "user@example.com", "John", "Doe", List.of("user"));
        setupSecurityContext(mockJwt);

        String keycloakId = jwtUtil.getCurrentKeycloakId();
        assertEquals("test-keycloak-id", keycloakId);
    }

    @Test
    void getCurrentUserEmailReturnsEmail() {
        mockJwt = createMockJwt("test-id", "user@example.com", "John", "Doe", List.of("user"));
        setupSecurityContext(mockJwt);

        String email = jwtUtil.getCurrentUserEmail();
        assertEquals("user@example.com", email);
    }

    @Test
    void getCurrentUserFirstNameReturnsGivenName() {
        mockJwt = createMockJwt("test-id", "user@example.com", "John", "Doe", List.of("user"));
        setupSecurityContext(mockJwt);

        String firstName = jwtUtil.getCurrentUserFirstName();
        assertEquals("John", firstName);
    }

    @Test
    void getCurrentUserLastNameReturnsFamilyName() {
        mockJwt = createMockJwt("test-id", "user@example.com", "John", "Doe", List.of("user"));
        setupSecurityContext(mockJwt);

        String lastName = jwtUtil.getCurrentUserLastName();
        assertEquals("Doe", lastName);
    }

    @Test
    void getCurrentUserRolesReturnsRolesFromRealmAccess() {
        mockJwt = createMockJwt("test-id", "user@example.com", "John", "Doe", List.of("user", "admin"));
        setupSecurityContext(mockJwt);

        List<String> roles = jwtUtil.getCurrentUserRoles();
        assertEquals(2, roles.size());
        assertTrue(roles.contains("user"));
        assertTrue(roles.contains("admin"));
    }

    @Test
    void isAdminReturnsTrueForAdminRole() {
        mockJwt = createMockJwt("test-id", "admin@example.com", "Admin", "User", List.of("admin"));
        setupSecurityContext(mockJwt);

        assertTrue(jwtUtil.isAdmin());
    }

    @Test
    void isAdminReturnsFalseForUserRole() {
        mockJwt = createMockJwt("test-id", "user@example.com", "Regular", "User", List.of("user"));
        setupSecurityContext(mockJwt);

        assertFalse(jwtUtil.isAdmin());
    }

    @Test
    void isUserReturnsTrueForUserRole() {
        mockJwt = createMockJwt("test-id", "user@example.com", "Regular", "User", List.of("user"));
        setupSecurityContext(mockJwt);

        assertTrue(jwtUtil.isUser());
    }

    @Test
    void methodsReturnNullWhenNoAuthentication() {
        SecurityContextHolder.clearContext();

        assertNull(jwtUtil.getCurrentKeycloakId());
        assertNull(jwtUtil.getCurrentUserEmail());
        assertNull(jwtUtil.getCurrentUserFirstName());
        assertNull(jwtUtil.getCurrentUserLastName());
        assertEquals(0, jwtUtil.getCurrentUserRoles().size());
        assertFalse(jwtUtil.isAdmin());
        assertFalse(jwtUtil.isUser());
    }

    private Jwt createMockJwt(String subject, String email, String givenName, String familyName, List<String> roles) {
        Jwt jwt = mock(Jwt.class);
        when(jwt.getSubject()).thenReturn(subject);
        when(jwt.getClaim("email")).thenReturn(email);
        when(jwt.getClaim("given_name")).thenReturn(givenName);
        when(jwt.getClaim("family_name")).thenReturn(familyName);
        when(jwt.getClaim("realm_access")).thenReturn(Map.of("roles", roles));
        when(jwt.getTokenValue()).thenReturn("mock-token");
        when(jwt.getIssuedAt()).thenReturn(Instant.now());
        when(jwt.getExpiresAt()).thenReturn(Instant.now().plusSeconds(3600));
        return jwt;
    }

    private void setupSecurityContext(Jwt jwt) {
        Authentication authentication = new JwtAuthenticationToken(jwt);
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
    }
}
