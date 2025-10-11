package com.travelmanager.service;

import com.travelmanager.dto.TravelGroupDTO;
import com.travelmanager.entity.TravelGroup;
import com.travelmanager.exception.ResourceNotFoundException;
import com.travelmanager.repository.TravelGroupRepository;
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
    private final AuthorizationService authorizationService;
    
    @Transactional(readOnly = true)
    public List<TravelGroupDTO> getAllTravelGroups() {
        return travelGroupRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public TravelGroupDTO getTravelGroupById(Long id) {
        return travelGroupRepository.findById(id)
                .map(this::convertToDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Travel group not found"));
    }
    
    @Transactional
    public TravelGroupDTO createTravelGroup(TravelGroupDTO dto) {
        TravelGroup travelGroup = new TravelGroup();
        travelGroup.setName(dto.getName());
        travelGroup.setDescription(dto.getDescription());
        return convertToDTO(travelGroupRepository.save(travelGroup));
    }
    
    @Transactional
    public TravelGroupDTO updateTravelGroup(Long id, TravelGroupDTO dto) {
        TravelGroup travelGroup = travelGroupRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Travel group not found"));
        travelGroup.setName(dto.getName());
        travelGroup.setDescription(dto.getDescription());
        return convertToDTO(travelGroupRepository.save(travelGroup));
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
    
    private TravelGroupDTO convertToDTO(TravelGroup travelGroup) {
        return new TravelGroupDTO(
                travelGroup.getId(),
                travelGroup.getName(),
                travelGroup.getDescription()
        );
    }
}
