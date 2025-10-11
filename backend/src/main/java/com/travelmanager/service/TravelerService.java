package com.travelmanager.service;

import com.travelmanager.dto.TravelerDTO;
import com.travelmanager.entity.Travel;
import com.travelmanager.entity.Traveler;
import com.travelmanager.exception.ResourceNotFoundException;
import com.travelmanager.repository.TravelRepository;
import com.travelmanager.repository.TravelerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TravelerService {
    
    private final TravelerRepository travelerRepository;
    private final TravelRepository travelRepository;
    
    @Transactional(readOnly = true)
    public List<TravelerDTO> getAllTravelers() {
        return travelerRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public TravelerDTO getTravelerById(Long id) {
        return travelerRepository.findById(id)
                .map(this::convertToDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Traveler not found"));
    }
    
    @Transactional(readOnly = true)
    public List<TravelerDTO> getTravelersByTravelId(Long travelId) {
        return travelerRepository.findByTravelId(travelId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public TravelerDTO createTraveler(TravelerDTO dto) {
        Travel travel = travelRepository.findById(dto.getTravelId())
                .orElseThrow(() -> new ResourceNotFoundException("Travel not found"));
        
        Traveler traveler = new Traveler();
        traveler.setFirstName(dto.getFirstName());
        traveler.setLastName(dto.getLastName());
        traveler.setEmail(dto.getEmail());
        traveler.setPhone(dto.getPhone());
        traveler.setDateOfBirth(dto.getDateOfBirth());
        traveler.setPassportNumber(dto.getPassportNumber());
        traveler.setPassportExpiry(dto.getPassportExpiry());
        traveler.setIdCardNumber(dto.getIdCardNumber());
        traveler.setIdCardExpiry(dto.getIdCardExpiry());
        traveler.setTravel(travel);
        
        return convertToDTO(travelerRepository.save(traveler));
    }
    
    @Transactional
    public TravelerDTO updateTraveler(Long id, TravelerDTO dto) {
        Traveler traveler = travelerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Traveler not found"));
        
        traveler.setFirstName(dto.getFirstName());
        traveler.setLastName(dto.getLastName());
        traveler.setEmail(dto.getEmail());
        traveler.setPhone(dto.getPhone());
        traveler.setDateOfBirth(dto.getDateOfBirth());
        traveler.setPassportNumber(dto.getPassportNumber());
        traveler.setPassportExpiry(dto.getPassportExpiry());
        traveler.setIdCardNumber(dto.getIdCardNumber());
        traveler.setIdCardExpiry(dto.getIdCardExpiry());
        
        return convertToDTO(travelerRepository.save(traveler));
    }
    
    @Transactional
    public void deleteTraveler(Long id) {
        Traveler traveler = travelerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Traveler not found"));
        traveler.setDeleted(true);
        traveler.setDeletedAt(java.time.LocalDateTime.now());
        travelerRepository.save(traveler);
    }
    
    private TravelerDTO convertToDTO(Traveler traveler) {
        return new TravelerDTO(
                traveler.getId(),
                traveler.getFirstName(),
                traveler.getLastName(),
                traveler.getEmail(),
                traveler.getPhone(),
                traveler.getDateOfBirth(),
                traveler.getPassportNumber(),
                traveler.getPassportExpiry(),
                traveler.getIdCardNumber(),
                traveler.getIdCardExpiry(),
                traveler.getTravel().getId(),
                traveler.getUser() != null ? traveler.getUser().getId() : null
        );
    }
}
