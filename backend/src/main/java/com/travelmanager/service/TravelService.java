package com.travelmanager.service;

import com.travelmanager.dto.TravelDTO;
import com.travelmanager.entity.Travel;
import com.travelmanager.entity.TravelGroup;
import com.travelmanager.repository.TravelGroupRepository;
import com.travelmanager.repository.TravelRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TravelService {
    
    private final TravelRepository travelRepository;
    private final TravelGroupRepository travelGroupRepository;
    
    @Transactional(readOnly = true)
    public List<TravelDTO> getAllTravels() {
        return travelRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public TravelDTO getTravelById(Long id) {
        return travelRepository.findById(id)
                .map(this::convertToDTO)
                .orElseThrow(() -> new RuntimeException("Travel not found"));
    }
    
    @Transactional(readOnly = true)
    public List<TravelDTO> getTravelsByGroupId(Long groupId) {
        return travelRepository.findByTravelGroupId(groupId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public TravelDTO createTravel(TravelDTO dto) {
        Travel travel = new Travel();
        travel.setName(dto.getName());
        travel.setDestination(dto.getDestination());
        travel.setStartDate(dto.getStartDate());
        travel.setEndDate(dto.getEndDate());
        travel.setDescription(dto.getDescription());
        
        if (dto.getTravelGroupId() != null) {
            TravelGroup travelGroup = travelGroupRepository.findById(dto.getTravelGroupId())
                    .orElseThrow(() -> new RuntimeException("Travel group not found"));
            travel.setTravelGroup(travelGroup);
        }
        
        return convertToDTO(travelRepository.save(travel));
    }
    
    @Transactional
    public TravelDTO updateTravel(Long id, TravelDTO dto) {
        Travel travel = travelRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Travel not found"));
        
        travel.setName(dto.getName());
        travel.setDestination(dto.getDestination());
        travel.setStartDate(dto.getStartDate());
        travel.setEndDate(dto.getEndDate());
        travel.setDescription(dto.getDescription());
        
        if (dto.getTravelGroupId() != null) {
            TravelGroup travelGroup = travelGroupRepository.findById(dto.getTravelGroupId())
                    .orElseThrow(() -> new RuntimeException("Travel group not found"));
            travel.setTravelGroup(travelGroup);
        }
        
        return convertToDTO(travelRepository.save(travel));
    }
    
    @Transactional
    public void deleteTravel(Long id) {
        travelRepository.deleteById(id);
    }
    
    private TravelDTO convertToDTO(Travel travel) {
        return new TravelDTO(
                travel.getId(),
                travel.getName(),
                travel.getDestination(),
                travel.getStartDate(),
                travel.getEndDate(),
                travel.getDescription(),
                travel.getTravelGroup() != null ? travel.getTravelGroup().getId() : null
        );
    }
}
