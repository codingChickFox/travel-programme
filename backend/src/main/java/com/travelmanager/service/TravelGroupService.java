package com.travelmanager.service;

import com.travelmanager.dto.TravelGroupDTO;
import com.travelmanager.entity.TravelGroup;
import com.travelmanager.entity.Traveler;
import com.travelmanager.exception.ResourceNotFoundException;
import com.travelmanager.mapper.TravelGroupMapper;
import com.travelmanager.repository.TravelGroupRepository;
import com.travelmanager.repository.TravelerRepository;
import com.travelmanager.security.AuthorizationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TravelGroupService {
    
    private final TravelGroupRepository travelGroupRepository;
    private final TravelerRepository travelerRepository;
    private final AuthorizationService authorizationService;
    private final TravelGroupMapper travelGroupMapper;
    
    @Transactional(readOnly = true)
    public List<TravelGroupDTO> getAllTravelGroups() {
        return travelGroupRepository.findAll().stream()
                .map(travelGroupMapper::toDto)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public TravelGroupDTO getTravelGroupById(Long id) {
        return travelGroupRepository.findById(id)
                .map(travelGroupMapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Travel group not found"));
    }
    
    @Transactional
    public TravelGroupDTO createTravelGroup(TravelGroupDTO dto) {
        TravelGroup travelGroup = travelGroupMapper.toEntity(dto);
        return travelGroupMapper.toDto(travelGroupRepository.save(travelGroup));
    }
    
    @Transactional
    public TravelGroupDTO updateTravelGroup(Long id, TravelGroupDTO dto) {
        TravelGroup travelGroup = travelGroupRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Travel group not found"));
        travelGroup.setName(dto.getName());
        travelGroup.setDescription(dto.getDescription());
        return travelGroupMapper.toDto(travelGroupRepository.save(travelGroup));
    }
    
    @Transactional
    public void deleteTravelGroup(Long id) {
        if (!authorizationService.canDelete()) {
            throw new AccessDeniedException("Only admins can delete travel groups");
        }
        
        TravelGroup travelGroup = travelGroupRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Travel group not found"));
        travelGroup.setDeleted(true);
        travelGroup.setDeletedAt(java.time.LocalDateTime.now());
        travelGroupRepository.save(travelGroup);
    }
    
    @Transactional
    public TravelGroupDTO addTravelerToGroup(Long groupId, Long travelerId) {
        TravelGroup group = travelGroupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("Travel group not found"));
        Traveler traveler = travelerRepository.findById(travelerId)
                .orElseThrow(() -> new ResourceNotFoundException("Traveler not found"));
        
        // Check if traveler is already in the group
        if (group.getTravelers().contains(traveler)) {
            throw new IllegalArgumentException("Traveler is already in this group");
        }
        
        group.getTravelers().add(traveler);
        traveler.getGroups().add(group);
        
        travelGroupRepository.save(group);
        return travelGroupMapper.toDto(group);
    }
    
    @Transactional
    public TravelGroupDTO removeTravelerFromGroup(Long groupId, Long travelerId) {
        TravelGroup group = travelGroupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("Travel group not found"));
        Traveler traveler = travelerRepository.findById(travelerId)
                .orElseThrow(() -> new ResourceNotFoundException("Traveler not found"));
        
        group.getTravelers().remove(traveler);
        traveler.getGroups().remove(group);
        
        travelGroupRepository.save(group);
        return travelGroupMapper.toDto(group);
    }
}
