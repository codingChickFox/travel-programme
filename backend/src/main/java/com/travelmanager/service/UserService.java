package com.travelmanager.service;

import com.travelmanager.entity.User;
import com.travelmanager.repository.UserRepository;
import com.travelmanager.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service for managing users and their roles.
 */
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;

    /**
     * Get or create user from JWT token information.
     * This synchronizes user data from Keycloak into the local database.
     */
    @Transactional
    public User getOrCreateCurrentUser() {
        String keycloakId = jwtUtil.getCurrentKeycloakId();
        if (keycloakId == null) {
            return null;
        }

        return userRepository.findByKeycloakId(keycloakId)
                .orElseGet(() -> createUserFromJwt(keycloakId));
    }

    private User createUserFromJwt(String keycloakId) {
        User user = new User();
        user.setKeycloakId(keycloakId);
        user.setEmail(jwtUtil.getCurrentUserEmail());
        user.setFirstName(jwtUtil.getCurrentUserFirstName());
        user.setLastName(jwtUtil.getCurrentUserLastName());
        
        // Determine role from JWT
        if (jwtUtil.isAdmin()) {
            user.setRole("ADMIN");
        } else {
            user.setRole("USER");
        }
        
        return userRepository.save(user);
    }

    /**
     * Get the current authenticated user.
     */
    public User getCurrentUser() {
        String keycloakId = jwtUtil.getCurrentKeycloakId();
        if (keycloakId == null) {
            return null;
        }
        return userRepository.findByKeycloakId(keycloakId).orElse(null);
    }

    /**
     * Check if current user is an admin.
     */
    public boolean isCurrentUserAdmin() {
        return jwtUtil.isAdmin();
    }
}
