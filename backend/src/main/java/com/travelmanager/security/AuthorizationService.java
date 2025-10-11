package com.travelmanager.security;

import com.travelmanager.entity.Expense;
import com.travelmanager.entity.Travel;
import com.travelmanager.entity.Traveler;
import com.travelmanager.entity.User;
import com.travelmanager.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Service for performing authorization checks based on user roles and ownership.
 */
@Service
@RequiredArgsConstructor
public class AuthorizationService {

    private final UserService userService;

    /**
     * Check if the current user can view a specific travel.
     * Admins can view all travels.
     * Users can only view travels they are included in as travelers.
     */
    public boolean canViewTravel(Travel travel) {
        if (userService.isCurrentUserAdmin()) {
            return true;
        }

        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            return false;
        }

        // Check if user is a traveler in this travel
        return travel.getTravelers().stream()
                .anyMatch(traveler -> traveler.getUser() != null && 
                         traveler.getUser().getId().equals(currentUser.getId()));
    }

    /**
     * Check if the current user can view a specific traveler's details.
     * Admins can view all travelers.
     * Users can only view travelers in travels they are part of.
     */
    public boolean canViewTraveler(Traveler traveler) {
        if (userService.isCurrentUserAdmin()) {
            return true;
        }

        return canViewTravel(traveler.getTravel());
    }

    /**
     * Check if the current user can view personal data of a traveler.
     * Admins can view all personal data.
     * Users can only view their own personal data.
     */
    public boolean canViewPersonalData(Traveler traveler) {
        if (userService.isCurrentUserAdmin()) {
            return true;
        }

        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            return false;
        }

        // Users can only see their own personal data
        return traveler.getUser() != null && 
               traveler.getUser().getId().equals(currentUser.getId());
    }

    /**
     * Check if the current user can view expenses for a travel.
     * Admins can view all expenses.
     * Users can view expenses for travels they are part of.
     */
    public boolean canViewExpense(Expense expense) {
        if (userService.isCurrentUserAdmin()) {
            return true;
        }

        return canViewTravel(expense.getTravel());
    }

    /**
     * Check if the current user can create resources.
     * Admins can create all resources.
     * Users can also create resources (travels, travelers, expenses) for their own use.
     */
    public boolean canCreate() {
        User currentUser = userService.getCurrentUser();
        return currentUser != null; // Both admin and user can create
    }

    /**
     * Check if the current user can delete resources.
     * Only admins can delete all resources.
     */
    public boolean canDelete() {
        return userService.isCurrentUserAdmin();
    }
}
