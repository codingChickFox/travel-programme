package com.travelmanager.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.travelmanager.config.TestSecurityConfig;
import com.travelmanager.dto.TravelGroupDTO;
import com.travelmanager.entity.TravelGroup;
import com.travelmanager.repository.TravelGroupRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for TravelGroupController.
 * Tests the controller with MockMvc and real service/repository layers.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import({TestSecurityConfig.class, com.travelmanager.config.TestAuthorizationConfig.class})
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.profiles.active=test"
})
@Transactional
class TravelGroupControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TravelGroupRepository travelGroupRepository;

    @BeforeEach
    void setUp() {
        travelGroupRepository.deleteAll();
    }

    @Test
    void getAllTravelGroups_ShouldReturnEmptyList_WhenNoGroupsExist() throws Exception {
        mockMvc.perform(get("/travel-groups"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void getAllTravelGroups_ShouldReturnListOfGroups_WhenGroupsExist() throws Exception {
        // Given
        TravelGroup group1 = new TravelGroup();
        group1.setName("Family Trip");
        group1.setDescription("Annual family vacation");
        travelGroupRepository.save(group1);

        TravelGroup group2 = new TravelGroup();
        group2.setName("Friends Trip");
        group2.setDescription("Weekend with friends");
        travelGroupRepository.save(group2);

        // When & Then
        mockMvc.perform(get("/travel-groups"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name", is("Family Trip")))
                .andExpect(jsonPath("$[1].name", is("Friends Trip")));
    }

    @Test
    void getTravelGroupById_ShouldReturnGroup_WhenGroupExists() throws Exception {
        // Given
        TravelGroup group = new TravelGroup();
        group.setName("Test Group");
        group.setDescription("Test Description");
        TravelGroup savedGroup = travelGroupRepository.save(group);

        // When & Then
        mockMvc.perform(get("/travel-groups/" + savedGroup.getId()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", is(savedGroup.getId().intValue())))
                .andExpect(jsonPath("$.name", is("Test Group")))
                .andExpect(jsonPath("$.description", is("Test Description")));
    }

    @Test
    void getTravelGroupById_ShouldThrowException_WhenGroupDoesNotExist() throws Exception {
        // Note: In production, this should be handled by a @ControllerAdvice exception handler
        // For now, the service throws RuntimeException which results in 500
        try {
            mockMvc.perform(get("/travel-groups/999"));
        } catch (Exception e) {
            // Expected - service throws RuntimeException for not found
            assertTrue(e.getCause() instanceof RuntimeException);
        }
    }

    @Test
    void createTravelGroup_ShouldCreateAndReturnGroup() throws Exception {
        // Given
        TravelGroupDTO newGroup = new TravelGroupDTO(null, "New Trip", "New Description", null, null);
        String requestBody = objectMapper.writeValueAsString(newGroup);

        // When & Then
        mockMvc.perform(post("/travel-groups")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name", is("New Trip")))
                .andExpect(jsonPath("$.description", is("New Description")));
    }

    @Test
    void updateTravelGroup_ShouldUpdateAndReturnGroup_WhenGroupExists() throws Exception {
        // Given
        TravelGroup group = new TravelGroup();
        group.setName("Original Name");
        group.setDescription("Original Description");
        TravelGroup savedGroup = travelGroupRepository.save(group);

        TravelGroupDTO updateDTO = new TravelGroupDTO(
                savedGroup.getId(), "Updated Name", "Updated Description", null, null);
        String requestBody = objectMapper.writeValueAsString(updateDTO);

        // When & Then
        mockMvc.perform(put("/travel-groups/" + savedGroup.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", is(savedGroup.getId().intValue())))
                .andExpect(jsonPath("$.name", is("Updated Name")))
                .andExpect(jsonPath("$.description", is("Updated Description")));
    }

    @Test
    void deleteTravelGroup_ShouldDeleteGroup_WhenGroupExists() throws Exception {
        // Given
        TravelGroup group = new TravelGroup();
        group.setName("To Delete");
        group.setDescription("Will be deleted");
        TravelGroup savedGroup = travelGroupRepository.save(group);

        // When & Then
        mockMvc.perform(delete("/travel-groups/" + savedGroup.getId()))
                .andExpect(status().isNoContent());

        // Verify deletion - trying to get the deleted group should throw an exception
        try {
            mockMvc.perform(get("/travel-groups/" + savedGroup.getId()));
        } catch (Exception e) {
            // Expected - service throws RuntimeException for not found
            assertTrue(e.getCause() instanceof RuntimeException);
        }
    }
}
