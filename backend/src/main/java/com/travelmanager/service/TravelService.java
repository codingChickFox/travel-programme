package com.travelmanager.service;

import com.travelmanager.dto.TravelDTO;
import com.travelmanager.dto.TravelDetailDTO;
import com.travelmanager.dto.TravelGroupDTO;
import com.travelmanager.dto.TravelerDTO;
import com.travelmanager.entity.Travel;
import com.travelmanager.entity.TravelGroup;
import com.travelmanager.entity.Traveler;
import com.travelmanager.exception.ResourceNotFoundException;
import com.travelmanager.mapper.TravelGroupMapper;
import com.travelmanager.mapper.TravelMapper;
import com.travelmanager.mapper.TravelerMapper;
import com.travelmanager.repository.TravelGroupRepository;
import com.travelmanager.repository.TravelRepository;
import com.travelmanager.repository.TravelerRepository;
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
public class TravelService {
    
    private final TravelRepository travelRepository;
    private final TravelGroupRepository travelGroupRepository;
    private final TravelerRepository travelerRepository;
    private final WikipediaService wikipediaService;
    private final CountryInfoService countryInfoService;
    private final AuthorizationService authorizationService;
    private final UserService userService;
    private final TravelMapper travelMapper;
    private final TravelGroupMapper travelGroupMapper;
    private final TravelerMapper travelerMapper;
    
    @Transactional(readOnly = true)
    public List<TravelDTO> getAllTravels() {
        return travelRepository.findAll().stream()
                .filter(authorizationService::canViewTravel)
                .map(travelMapper::toDto)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public TravelDTO getTravelById(Long id) {
        Travel travel = travelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Travel not found"));
        
        if (!authorizationService.canViewTravel(travel)) {
            throw new AccessDeniedException("You don't have permission to view this travel");
        }
        
        return travelMapper.toDto(travel);
    }
    
    @Transactional
    public TravelDTO createTravel(TravelDTO dto) {
        // Validate end date is at least one day after start date
        if (dto.getEndDate() != null && dto.getStartDate() != null) {
            if (!dto.getEndDate().isAfter(dto.getStartDate())) {
                throw new IllegalArgumentException("End date must be at least one day after start date");
            }
        }
        
        Travel travel = travelMapper.toEntity(dto);
        
        // Fetch Wikipedia link
        String wikiLink = wikipediaService.findWikipediaLink(dto.getCity(), dto.getCountry());
        travel.setWikipediaLink(wikiLink);
        
        // Fetch country info (currency and language)
        CountryInfoService.CountryInfo countryInfo = countryInfoService.getCountryInfo(dto.getCountry());
        if (countryInfo != null) {
            travel.setCurrency(countryInfo.getCurrency());
            travel.setOfficialLanguage(countryInfo.getOfficialLanguage());
        }
        
        // Add travel groups if provided
        if (dto.getGroupIds() != null && !dto.getGroupIds().isEmpty()) {
            Set<TravelGroup> groups = new HashSet<>();
            for (Long groupId : dto.getGroupIds()) {
                TravelGroup group = travelGroupRepository.findById(groupId)
                        .orElseThrow(() -> new ResourceNotFoundException("Travel group not found: " + groupId));
                groups.add(group);
                group.getTravels().add(travel);
            }
            travel.setGroups(groups);
        }
        
        Travel savedTravel = travelRepository.save(travel);
        
        // Add individual travelers if provided
        if (dto.getTravelerIds() != null && !dto.getTravelerIds().isEmpty()) {
            for (Long travelerId : dto.getTravelerIds()) {
                Traveler traveler = travelerRepository.findById(travelerId)
                        .orElseThrow(() -> new ResourceNotFoundException("Traveler not found: " + travelerId));
                traveler.setTravel(savedTravel);
                travelerRepository.save(traveler);
            }
        }
        
        return travelMapper.toDto(savedTravel);
    }
    
    @Transactional
    public TravelDTO updateTravel(Long id, TravelDTO dto) {
        // Validate end date is at least one day after start date
        if (dto.getEndDate() != null && dto.getStartDate() != null) {
            if (!dto.getEndDate().isAfter(dto.getStartDate())) {
                throw new IllegalArgumentException("End date must be at least one day after start date");
            }
        }
        
        Travel travel = travelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Travel not found"));
        
        travel.setName(dto.getName());
        travel.setCountry(dto.getCountry());
        travel.setCity(dto.getCity());
        travel.setStartDate(dto.getStartDate());
        travel.setEndDate(dto.getEndDate());
        
        // Fetch Wikipedia link
        String wikiLink = wikipediaService.findWikipediaLink(dto.getCity(), dto.getCountry());
        travel.setWikipediaLink(wikiLink);
        
        // Fetch country info
        CountryInfoService.CountryInfo countryInfo = countryInfoService.getCountryInfo(dto.getCountry());
        if (countryInfo != null) {
            travel.setCurrency(countryInfo.getCurrency());
            travel.setOfficialLanguage(countryInfo.getOfficialLanguage());
        }
        
        // Update groups if provided
        if (dto.getGroupIds() != null) {
            // Remove travel from old groups
            for (TravelGroup oldGroup : travel.getGroups()) {
                oldGroup.getTravels().remove(travel);
            }
            travel.getGroups().clear();
            
            // Add to new groups
            Set<TravelGroup> groups = new HashSet<>();
            for (Long groupId : dto.getGroupIds()) {
                TravelGroup group = travelGroupRepository.findById(groupId)
                        .orElseThrow(() -> new ResourceNotFoundException("Travel group not found: " + groupId));
                groups.add(group);
                group.getTravels().add(travel);
            }
            travel.setGroups(groups);
        }
        
        return travelMapper.toDto(travelRepository.save(travel));
    }
    
    @Transactional
    public void deleteTravel(Long id) {
        if (!authorizationService.canDelete()) {
            throw new AccessDeniedException("Only admins can delete travels");
        }
        
        Travel travel = travelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Travel not found"));
        travel.setDeleted(true);
        travel.setDeletedAt(java.time.LocalDateTime.now());
        travelRepository.save(travel);
    }
    
    @Transactional(readOnly = true)
    public TravelDetailDTO getTravelDetail(Long id) {
        Travel travel = travelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Travel not found"));
        
        if (!authorizationService.canViewTravel(travel)) {
            throw new AccessDeniedException("You don't have permission to view this travel");
        }
        
        TravelDetailDTO detailDTO = new TravelDetailDTO();
        detailDTO.setId(travel.getId());
        detailDTO.setName(travel.getName());
        detailDTO.setCountry(travel.getCountry());
        detailDTO.setCity(travel.getCity());
        detailDTO.setWikipediaLink(travel.getWikipediaLink());
        detailDTO.setCurrency(travel.getCurrency());
        detailDTO.setOfficialLanguage(travel.getOfficialLanguage());
        detailDTO.setStartDate(travel.getStartDate());
        detailDTO.setEndDate(travel.getEndDate());
        
        // Get all travelers directly assigned to this travel
        List<TravelerDTO> travelers = travel.getTravelers().stream()
                .filter(authorizationService::canViewTraveler)
                .map(traveler -> {
                    if (authorizationService.canViewPersonalData(traveler)) {
                        return travelerMapper.toDto(traveler);
                    } else {
                        return convertToPublicDTO(traveler);
                    }
                })
                .collect(Collectors.toList());
        
        // Get all groups assigned to this travel
        List<TravelGroupDTO> groups = travel.getGroups().stream()
                .map(travelGroupMapper::toDto)
                .collect(Collectors.toList());
        
        detailDTO.setTravelers(travelers);
        detailDTO.setGroups(groups);
        
        return detailDTO;
    }
    
    private TravelerDTO convertToPublicDTO(Traveler traveler) {
        return new TravelerDTO(
                traveler.getId(),
                traveler.getFirstName(),
                traveler.getLastName(),
                null, null, null, null, null, null, null, null, null,
                traveler.getTravel() != null ? traveler.getTravel().getId() : null,
                null, null
        );
    }
}
