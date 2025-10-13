package com.travelmanager.mapper;

import com.travelmanager.dto.TravelDTO;
import com.travelmanager.entity.Travel;
import com.travelmanager.entity.TravelGroup;
import com.travelmanager.entity.Traveler;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.Named;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface TravelMapper {
    
    @Mapping(source = "groups", target = "groupIds", qualifiedByName = "groupsToIds")
    @Mapping(source = "travelers", target = "travelerIds", qualifiedByName = "travelersToIds")
    TravelDTO toDto(Travel travel);
    
    @Mapping(target = "travelers", ignore = true)
    @Mapping(target = "expenses", ignore = true)
    @Mapping(target = "groups", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    Travel toEntity(TravelDTO dto);
    
    @Named("groupsToIds")
    default Set<Long> groupsToIds(Set<TravelGroup> groups) {
        if (groups == null) return null;
        return groups.stream()
                .map(TravelGroup::getId)
                .collect(Collectors.toSet());
    }
    
    @Named("travelersToIds")
    default Set<Long> travelersToIds(List<Traveler> travelers) {
        if (travelers == null) return null;
        return travelers.stream()
                .map(Traveler::getId)
                .collect(Collectors.toSet());
    }
}
