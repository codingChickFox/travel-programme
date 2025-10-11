package com.travelmanager.service;

import com.travelmanager.dto.TravelerDTO;
import com.travelmanager.dto.TravelerPublicDTO;
import com.travelmanager.entity.Travel;
import com.travelmanager.entity.Traveler;
import com.travelmanager.entity.User;
import com.travelmanager.exception.ResourceNotFoundException;
import com.travelmanager.repository.TravelRepository;
import com.travelmanager.repository.TravelerRepository;
import com.travelmanager.repository.UserRepository;
import com.travelmanager.security.AuthorizationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TravelerService {
    
    private final TravelerRepository travelerRepository;
    private final TravelRepository travelRepository;
    private final UserRepository userRepository;
    private final AuthorizationService authorizationService;
    private final UserService userService;
    
    @Transactional(readOnly = true)
    public List<TravelerDTO> getAllTravelers() {
        return travelerRepository.findAll().stream()
                .filter(authorizationService::canViewTraveler)
                .map(traveler -> {
                    // Return full DTO if user can view personal data, otherwise public DTO
                    if (authorizationService.canViewPersonalData(traveler)) {
                        return convertToDTO(traveler);
                    } else {
                        return convertToPublicDTO(traveler);
                    }
                })
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public TravelerDTO getTravelerById(Long id) {
        Traveler traveler = travelerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Traveler not found"));
        
        if (!authorizationService.canViewTraveler(traveler)) {
            throw new AccessDeniedException("You don't have permission to view this traveler");
        }
        
        // Return full DTO if user can view personal data, otherwise public DTO
        if (authorizationService.canViewPersonalData(traveler)) {
            return convertToDTO(traveler);
        } else {
            return convertToPublicDTO(traveler);
        }
    }
    
    @Transactional(readOnly = true)
    public List<TravelerDTO> getTravelersByTravelId(Long travelId) {
        return travelerRepository.findByTravelId(travelId).stream()
                .filter(authorizationService::canViewTraveler)
                .map(traveler -> {
                    // Return full DTO if user can view personal data, otherwise public DTO
                    if (authorizationService.canViewPersonalData(traveler)) {
                        return convertToDTO(traveler);
                    } else {
                        return convertToPublicDTO(traveler);
                    }
                })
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
        
        // Link traveler to user if userId is provided
        if (dto.getUserId() != null) {
            User user = userRepository.findById(dto.getUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));
            traveler.setUser(user);
        }
        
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
        if (!authorizationService.canDelete()) {
            throw new AccessDeniedException("Only admins can delete travelers");
        }
        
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
    
    private TravelerDTO convertToPublicDTO(Traveler traveler) {
        // Return a TravelerDTO with only public information (no personal data)
        return new TravelerDTO(
                traveler.getId(),
                traveler.getFirstName(),
                traveler.getLastName(),
                null, // email hidden
                null, // phone hidden
                null, // dateOfBirth hidden
                null, // passportNumber hidden
                null, // passportExpiry hidden
                null, // idCardNumber hidden
                null, // idCardExpiry hidden
                traveler.getTravel().getId(),
                null  // userId hidden
        );
    }
}
