package com.travelmanager.config;

import com.travelmanager.security.AuthorizationService;
import com.travelmanager.service.UserService;
import org.mockito.Mockito;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

/**
 * Test configuration that provides mock authorization services for tests.
 * This allows tests to run without authentication/authorization checks.
 */
@TestConfiguration
public class TestAuthorizationConfig {

    @Bean
    @Primary
    public UserService mockUserService() {
        UserService userService = Mockito.mock(UserService.class);
        // By default, return true for admin checks (allows all operations in tests)
        Mockito.when(userService.isCurrentUserAdmin()).thenReturn(true);
        return userService;
    }

    @Bean
    @Primary
    public AuthorizationService mockAuthorizationService() {
        AuthorizationService authService = Mockito.mock(AuthorizationService.class);
        // By default, allow all operations in tests
        Mockito.when(authService.canViewTravel(Mockito.any())).thenReturn(true);
        Mockito.when(authService.canViewTraveler(Mockito.any())).thenReturn(true);
        Mockito.when(authService.canViewPersonalData(Mockito.any())).thenReturn(true);
        Mockito.when(authService.canViewExpense(Mockito.any())).thenReturn(true);
        Mockito.when(authService.canCreate()).thenReturn(true);
        Mockito.when(authService.canDelete()).thenReturn(true);
        return authService;
    }
}
