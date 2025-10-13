package com.travelmanager.service;

import com.travelmanager.dto.TravelDTO;
import com.travelmanager.entity.Travel;
import com.travelmanager.exception.ResourceNotFoundException;
import com.travelmanager.repository.TravelRepository;
import com.travelmanager.security.AuthorizationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TravelService {
    
    private final TravelRepository travelRepository;
    private final WikipediaService wikipediaService;
    private final CountryInfoService countryInfoService;
    private final AuthorizationService authorizationService;
    private final UserService userService;
    
    @Transactional(readOnly = true)
    public List<TravelDTO> getAllTravels() {
        return travelRepository.findAll().stream()
                .filter(authorizationService::canViewTravel)
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public TravelDTO getTravelById(Long id) {
        Travel travel = travelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Travel not found"));
        
        if (!authorizationService.canViewTravel(travel)) {
            throw new AccessDeniedException("You don't have permission to view this travel");
        }
        
        return convertToDTO(travel);
    }
    
    @Transactional
    public TravelDTO createTravel(TravelDTO dto) {
        Travel travel = new Travel();
        travel.setName(dto.getName());
        travel.setCountry(dto.getCountry());
        travel.setCity(dto.getCity());
        travel.setStartDate(dto.getStartDate());
        travel.setEndDate(dto.getEndDate());
        
        // Fetch Wikipedia link
        String wikiLink = wikipediaService.findWikipediaLink(dto.getCity(), dto.getCountry());
        travel.setWikipediaLink(wikiLink);
        
        // Fetch country info (currency and language)
        CountryInfoService.CountryInfo countryInfo = countryInfoService.getCountryInfo(dto.getCountry());
        if (countryInfo != null) {
            travel.setCurrency(countryInfo.getCurrency());
            travel.setOfficialLanguage(countryInfo.getOfficialLanguage());
        }
        
        return convertToDTO(travelRepository.save(travel));
    }
    
    @Transactional
    public TravelDTO updateTravel(Long id, TravelDTO dto) {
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
        
        return convertToDTO(travelRepository.save(travel));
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
    
    private TravelDTO convertToDTO(Travel travel) {
        return new TravelDTO(
                travel.getId(),
                travel.getName(),
                travel.getCountry(),
                travel.getCity(),
                travel.getWikipediaLink(),
                travel.getCurrency(),
                travel.getOfficialLanguage(),
                travel.getStartDate(),
                travel.getEndDate()
        );
    }
}
