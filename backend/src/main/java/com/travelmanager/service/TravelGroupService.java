package com.travelmanager.service;

import com.travelmanager.dto.TravelGroupDTO;
import com.travelmanager.entity.TravelGroup;
import com.travelmanager.repository.TravelGroupRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TravelGroupService {
    
    private final TravelGroupRepository travelGroupRepository;
    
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
                .orElseThrow(() -> new RuntimeException("Travel group not found"));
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
                .orElseThrow(() -> new RuntimeException("Travel group not found"));
        travelGroup.setName(dto.getName());
        travelGroup.setDescription(dto.getDescription());
        return convertToDTO(travelGroupRepository.save(travelGroup));
    }
    
    @Transactional
    public void deleteTravelGroup(Long id) {
        travelGroupRepository.deleteById(id);
    }
    
    private TravelGroupDTO convertToDTO(TravelGroup travelGroup) {
        return new TravelGroupDTO(
                travelGroup.getId(),
                travelGroup.getName(),
                travelGroup.getDescription()
        );
    }
}
