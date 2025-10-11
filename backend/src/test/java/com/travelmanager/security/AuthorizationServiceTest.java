package com.travelmanager.security;

import com.travelmanager.entity.Travel;
import com.travelmanager.entity.Traveler;
import com.travelmanager.entity.User;
import com.travelmanager.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

/**
 * Unit tests for AuthorizationService.
 */
@ExtendWith(MockitoExtension.class)
class AuthorizationServiceTest {

    @Mock
    private UserService userService;

    private AuthorizationService authorizationService;

    private User adminUser;
    private User regularUser;
    private Travel travel;
    private Traveler traveler1;
    private Traveler traveler2;

    @BeforeEach
    void setUp() {
        authorizationService = new AuthorizationService(userService);

        // Create admin user
        adminUser = new User();
        adminUser.setId(1L);
        adminUser.setRole("ADMIN");
        adminUser.setEmail("admin@example.com");

        // Create regular user
        regularUser = new User();
        regularUser.setId(2L);
        regularUser.setRole("USER");
        regularUser.setEmail("user@example.com");

        // Create travel
        travel = new Travel();
        travel.setId(1L);
        travel.setName("Test Travel");
        travel.setTravelers(new ArrayList<>());

        // Create travelers
        traveler1 = new Traveler();
        traveler1.setId(1L);
        traveler1.setFirstName("John");
        traveler1.setLastName("Doe");
        traveler1.setEmail("john@example.com");
        traveler1.setUser(regularUser);
        traveler1.setTravel(travel);

        traveler2 = new Traveler();
        traveler2.setId(2L);
        traveler2.setFirstName("Jane");
        traveler2.setLastName("Smith");
        traveler2.setEmail("jane@example.com");
        traveler2.setTravel(travel);

        travel.getTravelers().add(traveler1);
        travel.getTravelers().add(traveler2);
    }

    @Test
    void adminCanViewAnyTravel() {
        when(userService.isCurrentUserAdmin()).thenReturn(true);

        assertTrue(authorizationService.canViewTravel(travel));
    }

    @Test
    void userCanViewTravelTheyAreIn() {
        when(userService.isCurrentUserAdmin()).thenReturn(false);
        when(userService.getCurrentUser()).thenReturn(regularUser);

        assertTrue(authorizationService.canViewTravel(travel));
    }

    @Test
    void userCannotViewTravelTheyAreNotIn() {
        when(userService.isCurrentUserAdmin()).thenReturn(false);
        when(userService.getCurrentUser()).thenReturn(regularUser);

        Travel anotherTravel = new Travel();
        anotherTravel.setId(2L);
        anotherTravel.setTravelers(new ArrayList<>());

        assertFalse(authorizationService.canViewTravel(anotherTravel));
    }

    @Test
    void adminCanViewPersonalData() {
        when(userService.isCurrentUserAdmin()).thenReturn(true);

        assertTrue(authorizationService.canViewPersonalData(traveler1));
        assertTrue(authorizationService.canViewPersonalData(traveler2));
    }

    @Test
    void userCanViewOwnPersonalData() {
        when(userService.isCurrentUserAdmin()).thenReturn(false);
        when(userService.getCurrentUser()).thenReturn(regularUser);

        assertTrue(authorizationService.canViewPersonalData(traveler1));
    }

    @Test
    void userCannotViewOthersPersonalData() {
        when(userService.isCurrentUserAdmin()).thenReturn(false);
        when(userService.getCurrentUser()).thenReturn(regularUser);

        assertFalse(authorizationService.canViewPersonalData(traveler2));
    }

    @Test
    void onlyAdminCanDelete() {
        when(userService.isCurrentUserAdmin()).thenReturn(true);
        assertTrue(authorizationService.canDelete());

        when(userService.isCurrentUserAdmin()).thenReturn(false);
        assertFalse(authorizationService.canDelete());
    }

    @Test
    void bothAdminAndUserCanCreate() {
        when(userService.getCurrentUser()).thenReturn(adminUser);
        assertTrue(authorizationService.canCreate());

        when(userService.getCurrentUser()).thenReturn(regularUser);
        assertTrue(authorizationService.canCreate());

        when(userService.getCurrentUser()).thenReturn(null);
        assertFalse(authorizationService.canCreate());
    }
}
