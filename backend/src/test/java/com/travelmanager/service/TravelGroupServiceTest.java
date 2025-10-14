package com.travelmanager.service;

import com.travelmanager.dto.TravelGroupDTO;
import com.travelmanager.entity.TravelGroup;
import com.travelmanager.exception.ResourceNotFoundException;
import com.travelmanager.repository.TravelGroupRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for TravelGroupService.
 * Tests the service layer in isolation using mocked repositories.
 */
@ExtendWith(MockitoExtension.class)
class TravelGroupServiceTest {

    @Mock
    private TravelGroupRepository travelGroupRepository;
    
    @Mock
    private com.travelmanager.security.AuthorizationService authorizationService;
    
    @Mock
    private com.travelmanager.mapper.TravelGroupMapper travelGroupMapper;

    @InjectMocks
    private TravelGroupService travelGroupService;

    private TravelGroup testGroup;
    private TravelGroupDTO testGroupDTO;

    @BeforeEach
    void setUp() {
        testGroup = new TravelGroup();
        testGroup.setId(1L);
        testGroup.setName("Family Trip");
        testGroup.setDescription("Annual family vacation");

        testGroupDTO = new TravelGroupDTO(1L, "Family Trip", "Annual family vacation", null, null);
    }

    @Test
    void getAllTravelGroups_ShouldReturnListOfGroups() {
        // Given
        TravelGroup group2 = new TravelGroup();
        group2.setId(2L);
        group2.setName("Friends Trip");
        group2.setDescription("Weekend with friends");
        
        TravelGroupDTO groupDTO2 = new TravelGroupDTO(2L, "Friends Trip", "Weekend with friends", null, null);

        when(travelGroupRepository.findAll()).thenReturn(Arrays.asList(testGroup, group2));
        when(travelGroupMapper.toDto(testGroup)).thenReturn(testGroupDTO);
        when(travelGroupMapper.toDto(group2)).thenReturn(groupDTO2);

        // When
        List<TravelGroupDTO> result = travelGroupService.getAllTravelGroups();

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Family Trip", result.get(0).getName());
        assertEquals("Friends Trip", result.get(1).getName());
        verify(travelGroupRepository, times(1)).findAll();
        verify(travelGroupMapper, times(2)).toDto(any(TravelGroup.class));
    }

    @Test
    void getTravelGroupById_WhenExists_ShouldReturnGroup() {
        // Given
        when(travelGroupRepository.findById(1L)).thenReturn(Optional.of(testGroup));
        when(travelGroupMapper.toDto(testGroup)).thenReturn(testGroupDTO);

        // When
        TravelGroupDTO result = travelGroupService.getTravelGroupById(1L);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Family Trip", result.getName());
        assertEquals("Annual family vacation", result.getDescription());
        verify(travelGroupRepository, times(1)).findById(1L);
        verify(travelGroupMapper, times(1)).toDto(testGroup);
    }

    @Test
    void getTravelGroupById_WhenNotExists_ShouldThrowException() {
        // Given
        when(travelGroupRepository.findById(99L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> {
            travelGroupService.getTravelGroupById(99L);
        });
        verify(travelGroupRepository, times(1)).findById(99L);
    }

    @Test
    void createTravelGroup_ShouldSaveAndReturnNewGroup() {
        // Given
        TravelGroupDTO newGroupDTO = new TravelGroupDTO(null, "New Trip", "New description", null, null);
        TravelGroup newGroup = new TravelGroup();
        newGroup.setName("New Trip");
        newGroup.setDescription("New description");
        
        TravelGroup savedGroup = new TravelGroup();
        savedGroup.setId(3L);
        savedGroup.setName("New Trip");
        savedGroup.setDescription("New description");
        
        TravelGroupDTO savedGroupDTO = new TravelGroupDTO(3L, "New Trip", "New description", null, null);

        when(travelGroupMapper.toEntity(newGroupDTO)).thenReturn(newGroup);
        when(travelGroupRepository.save(any(TravelGroup.class))).thenReturn(savedGroup);
        when(travelGroupMapper.toDto(savedGroup)).thenReturn(savedGroupDTO);

        // When
        TravelGroupDTO result = travelGroupService.createTravelGroup(newGroupDTO);

        // Then
        assertNotNull(result);
        assertEquals(3L, result.getId());
        assertEquals("New Trip", result.getName());
        assertEquals("New description", result.getDescription());
        verify(travelGroupRepository, times(1)).save(any(TravelGroup.class));
        verify(travelGroupMapper, times(1)).toEntity(newGroupDTO);
        verify(travelGroupMapper, times(1)).toDto(savedGroup);
    }

    @Test
    void updateTravelGroup_WhenExists_ShouldUpdateAndReturn() {
        // Given
        TravelGroupDTO updateDTO = new TravelGroupDTO(1L, "Updated Trip", "Updated description", null, null);
        TravelGroup updatedGroup = new TravelGroup();
        updatedGroup.setId(1L);
        updatedGroup.setName("Updated Trip");
        updatedGroup.setDescription("Updated description");
        
        TravelGroupDTO updatedGroupDTO = new TravelGroupDTO(1L, "Updated Trip", "Updated description", null, null);

        when(travelGroupRepository.findById(1L)).thenReturn(Optional.of(testGroup));
        when(travelGroupRepository.save(any(TravelGroup.class))).thenReturn(updatedGroup);
        when(travelGroupMapper.toDto(updatedGroup)).thenReturn(updatedGroupDTO);

        // When
        TravelGroupDTO result = travelGroupService.updateTravelGroup(1L, updateDTO);

        // Then
        assertNotNull(result);
        assertEquals("Updated Trip", result.getName());
        assertEquals("Updated description", result.getDescription());
        verify(travelGroupRepository, times(1)).findById(1L);
        verify(travelGroupRepository, times(1)).save(any(TravelGroup.class));
        verify(travelGroupMapper, times(1)).toDto(updatedGroup);
    }

    @Test
    void updateTravelGroup_WhenNotExists_ShouldThrowException() {
        // Given
        TravelGroupDTO updateDTO = new TravelGroupDTO(99L, "Updated Trip", "Updated description", null, null);
        when(travelGroupRepository.findById(99L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> {
            travelGroupService.updateTravelGroup(99L, updateDTO);
        });
        verify(travelGroupRepository, times(1)).findById(99L);
        verify(travelGroupRepository, never()).save(any(TravelGroup.class));
    }

    @Test
    void deleteTravelGroup_ShouldCallDeleteById() {
        // Given
        Long groupId = 1L;
        when(authorizationService.canDelete()).thenReturn(true);
        when(travelGroupRepository.findById(groupId)).thenReturn(Optional.of(testGroup));
        when(travelGroupRepository.save(any(TravelGroup.class))).thenReturn(testGroup);

        // When
        travelGroupService.deleteTravelGroup(groupId);

        // Then
        verify(travelGroupRepository, times(1)).findById(groupId);
        verify(travelGroupRepository, times(1)).save(any(TravelGroup.class));
    }
}
