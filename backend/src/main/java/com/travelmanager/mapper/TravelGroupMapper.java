package com.travelmanager.mapper;

import com.travelmanager.dto.TravelGroupDTO;
import com.travelmanager.entity.Travel;
import com.travelmanager.entity.TravelGroup;
import com.travelmanager.entity.Traveler;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.Named;

import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface TravelGroupMapper {
    
    @Mapping(source = "travelers", target = "travelerIds", qualifiedByName = "travelersToIds")
    @Mapping(source = "travels", target = "travelIds", qualifiedByName = "travelsToIds")
    TravelGroupDTO toDto(TravelGroup travelGroup);
    
    @Mapping(target = "travelers", ignore = true)
    @Mapping(target = "travels", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    TravelGroup toEntity(TravelGroupDTO dto);
    
    @Named("travelersToIds")
    default Set<Long> travelersToIds(Set<Traveler> travelers) {
        if (travelers == null) return null;
        return travelers.stream()
                .map(Traveler::getId)
                .collect(Collectors.toSet());
    }
    
    @Named("travelsToIds")
    default Set<Long> travelsToIds(Set<Travel> travels) {
        if (travels == null) return null;
        return travels.stream()
                .map(Travel::getId)
                .collect(Collectors.toSet());
    }
}
