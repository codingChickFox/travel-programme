package com.travelmanager.service;

import com.travelmanager.dto.TravelerDTO;
import com.travelmanager.entity.Travel;
import com.travelmanager.entity.TravelGroup;
import com.travelmanager.entity.Traveler;
import com.travelmanager.entity.User;
import com.travelmanager.exception.ResourceNotFoundException;
import com.travelmanager.mapper.TravelerMapper;
import com.travelmanager.repository.TravelGroupRepository;
import com.travelmanager.repository.TravelRepository;
import com.travelmanager.repository.TravelerRepository;
import com.travelmanager.repository.UserRepository;
import com.travelmanager.security.AuthorizationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TravelerService {
    
    private final TravelerRepository travelerRepository;
    private final TravelRepository travelRepository;
    private final UserRepository userRepository;
    private final TravelGroupRepository travelGroupRepository;
    private final AuthorizationService authorizationService;
    private final UserService userService;
    private final TravelerMapper travelerMapper;
    
    @Transactional(readOnly = true)
    public List<TravelerDTO> getAllTravelers() {
        return travelerRepository.findAll().stream()
                .filter(authorizationService::canViewTraveler)
                .map(traveler -> {
                    // Return full DTO if user can view personal data, otherwise public DTO
                    if (authorizationService.canViewPersonalData(traveler)) {
                        return travelerMapper.toDto(traveler);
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
            return travelerMapper.toDto(traveler);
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
                        return travelerMapper.toDto(traveler);
                    } else {
                        return convertToPublicDTO(traveler);
                    }
                })
                .collect(Collectors.toList());
    }
    
    @Transactional
    public TravelerDTO createTraveler(TravelerDTO dto) {
        Traveler traveler = travelerMapper.toEntity(dto);
        
        // Set travel if provided
        if (dto.getTravelId() != null) {
            Travel travel = travelRepository.findById(dto.getTravelId())
                    .orElseThrow(() -> new ResourceNotFoundException("Travel not found"));
            traveler.setTravel(travel);
        }
        
        // Link traveler to user if userId is provided
        if (dto.getUserId() != null) {
            User user = userRepository.findById(dto.getUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));
            traveler.setUser(user);
        }
        
        // Add traveler to groups if provided
        if (dto.getGroupIds() != null && !dto.getGroupIds().isEmpty()) {
            Set<TravelGroup> groups = new HashSet<>();
            for (Long groupId : dto.getGroupIds()) {
                TravelGroup group = travelGroupRepository.findById(groupId)
                        .orElseThrow(() -> new ResourceNotFoundException("Travel group not found: " + groupId));
                groups.add(group);
            }
            traveler.setGroups(groups);
        }
        
        return travelerMapper.toDto(travelerRepository.save(traveler));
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
        traveler.setDrivingLicenseNumber(dto.getDrivingLicenseNumber());
        traveler.setDrivingLicenseExpiry(dto.getDrivingLicenseExpiry());
        
        // Update groups if provided
        if (dto.getGroupIds() != null) {
            Set<TravelGroup> groups = new HashSet<>();
            for (Long groupId : dto.getGroupIds()) {
                TravelGroup group = travelGroupRepository.findById(groupId)
                        .orElseThrow(() -> new ResourceNotFoundException("Travel group not found: " + groupId));
                groups.add(group);
            }
            traveler.setGroups(groups);
        }
        
        return travelerMapper.toDto(travelerRepository.save(traveler));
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
                null, // drivingLicenseNumber hidden
                null, // drivingLicenseExpiry hidden
                traveler.getTravel() != null ? traveler.getTravel().getId() : null,
                null, // userId hidden
                null  // groupIds hidden
        );
    }
}
